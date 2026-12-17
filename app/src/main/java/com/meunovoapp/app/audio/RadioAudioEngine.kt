package com.meunovoapp.app.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.*
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import android.net.wifi.WifiManager
import android.util.Log
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.MulticastSocket
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.sin
import kotlin.math.sqrt

enum class RadioMode {
    WIFI_LOCAL,
    INTERNET_GLOBAL
}

/**
 * Motor de Áudio Comunicador PTT Walkie-Talkie Tático Nextel.
 * Possui o Beep autêntico Nextel Direct Connect, transmissão de voz em tempo real
 * e integração total com o Servidor de Relay UDP de Voz PTT Global.
 */
class RadioAudioEngine(private val context: Context) {

    private var scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // Unique Sender ID per session to filter out self-packets (prevents feedback echo)
    private val senderIdBytes: ByteArray = UUID.randomUUID().toString().replace("-", "").take(8).toByteArray(Charsets.UTF_8)

    // State Flows
    private val _isEngineActive = MutableStateFlow(true)
    val isEngineActive: StateFlow<Boolean> = _isEngineActive.asStateFlow()

    private val _isTransmitting = MutableStateFlow(false)
    val isTransmitting: StateFlow<Boolean> = _isTransmitting.asStateFlow()

    private val _isReceiving = MutableStateFlow(false)
    val isReceiving: StateFlow<Boolean> = _isReceiving.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _currentMode = MutableStateFlow(RadioMode.WIFI_LOCAL)
    val currentMode: StateFlow<RadioMode> = _currentMode.asStateFlow()

    private val _activeChannel = MutableStateFlow("CH-01 MILITAR")
    val activeChannel: StateFlow<String> = _activeChannel.asStateFlow()

    private val _connectionStatus = MutableStateFlow("Sintonizado | Canal Silencioso (Squelch)")
    val connectionStatus: StateFlow<String> = _connectionStatus.asStateFlow()

    // Wi-Fi Multicast Socket (Rede Local Subnet)
    private var multicastSocket: MulticastSocket? = null
    private var multicastLock: WifiManager.MulticastLock? = null
    private val MULTICAST_IP = "239.255.255.250"
    private val MULTICAST_PORT = 9999

    // Global Internet PTT Relay Socket & Ports
    private var globalSocket: DatagramSocket? = null
    var globalServerHost = "45.181.33.218" // IP Público do Servidor Relay de Voz PTT Global

    private val channelPorts = mapOf(
        "CH-01 MILITAR" to 60001,
        "CH-02 TÁTICO" to 60002,
        "CH-03 OPERAÇÕES" to 60003,
        "CH-04 COMANDO" to 60004,
        "CH-05 VIP 🔒" to 60005
    )

    // Audio Engine Constants (16kHz Mono 16-bit PCM for ultra-low latency voice)
    private val SAMPLE_RATE = 16000
    private val CHANNEL_CONFIG_IN = AudioFormat.CHANNEL_IN_MONO
    private val CHANNEL_CONFIG_OUT = AudioFormat.CHANNEL_OUT_MONO
    private val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    private val VOLUME_BOOST_GAIN = 2.5f

    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var noiseSuppressor: NoiseSuppressor? = null
    private var automaticGainControl: AutomaticGainControl? = null

    private var recordJob: Job? = null
    private var receiveJob: Job? = null
    private var playbackJob: Job? = null
    private var heartbeatJob: Job? = null

    private val audioBufferQueue = ConcurrentLinkedQueue<ByteArray>()

    init {
        startEngine()
    }

    /**
     * Toca o Beep Autêntico do Nextel de Início de Transmissão PTT ("PI-PÍP!")
     * Sequência de 2 tons agudos rápidos: 1800 Hz (35ms) + 2400 Hz (40ms)
     */
    fun playPttStartBeep() {
        scope.launch {
            try {
                val pcmBeep = generateNextelStartBeepPcm()
                audioTrack?.write(pcmBeep, 0, pcmBeep.size)
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Erro Nextel Start Beep: ${e.message}")
            }
        }
    }

    /**
     * Toca o Roger Beep Autêntico do Nextel de Término de Transmissão PTT ("PÍP-PI-PÓP!")
     * Sequência de 3 tons decrescentes: 2400 Hz (30ms) -> 1800 Hz (35ms) -> 1200 Hz (40ms)
     */
    fun playPttEndBeep() {
        scope.launch {
            try {
                val pcmBeep = generateNextelEndBeepPcm()
                audioTrack?.write(pcmBeep, 0, pcmBeep.size)
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Erro Nextel End Beep: ${e.message}")
            }
        }
    }

    private fun generateNextelStartBeepPcm(): ByteArray {
        val tone1Samples = (35 * SAMPLE_RATE / 1000)
        val tone2Samples = (40 * SAMPLE_RATE / 1000)
        val totalSamples = tone1Samples + tone2Samples
        val pcm = ByteArray(totalSamples * 2)

        var idx = 0
        // Tone 1: 1800 Hz
        for (i in 0 until tone1Samples) {
            val angle = 2.0 * Math.PI * i / (SAMPLE_RATE / 1800.0)
            val sample = (sin(angle) * 28000).toInt().coerceIn(-32768, 32767).toShort()
            pcm[idx++] = (sample.toInt() and 0xFF).toByte()
            pcm[idx++] = (sample.toInt() shr 8 and 0xFF).toByte()
        }
        // Tone 2: 2400 Hz
        for (i in 0 until tone2Samples) {
            val angle = 2.0 * Math.PI * i / (SAMPLE_RATE / 2400.0)
            val sample = (sin(angle) * 28000).toInt().coerceIn(-32768, 32767).toShort()
            pcm[idx++] = (sample.toInt() and 0xFF).toByte()
            pcm[idx++] = (sample.toInt() shr 8 and 0xFF).toByte()
        }
        return pcm
    }

    private fun generateNextelEndBeepPcm(): ByteArray {
        val tone1Samples = (30 * SAMPLE_RATE / 1000)
        val tone2Samples = (35 * SAMPLE_RATE / 1000)
        val tone3Samples = (40 * SAMPLE_RATE / 1000)
        val totalSamples = tone1Samples + tone2Samples + tone3Samples
        val pcm = ByteArray(totalSamples * 2)

        var idx = 0
        // Tone 1: 2400 Hz
        for (i in 0 until tone1Samples) {
            val angle = 2.0 * Math.PI * i / (SAMPLE_RATE / 2400.0)
            val sample = (sin(angle) * 26000).toInt().coerceIn(-32768, 32767).toShort()
            pcm[idx++] = (sample.toInt() and 0xFF).toByte()
            pcm[idx++] = (sample.toInt() shr 8 and 0xFF).toByte()
        }
        // Tone 2: 1800 Hz
        for (i in 0 until tone2Samples) {
            val angle = 2.0 * Math.PI * i / (SAMPLE_RATE / 1800.0)
            val sampleVal = (sin(angle) * 26000).toInt().coerceIn(-32768, 32767).toShort()
            pcm[idx++] = (sampleVal.toInt() and 0xFF).toByte()
            pcm[idx++] = (sampleVal.toInt() shr 8 and 0xFF).toByte()
        }
        // Tone 3: 1200 Hz
        for (i in 0 until tone3Samples) {
            val angle = 2.0 * Math.PI * i / (SAMPLE_RATE / 1200.0)
            val sample = (sin(angle) * 24000).toInt().coerceIn(-32768, 32767).toShort()
            pcm[idx++] = (sample.toInt() and 0xFF).toByte()
            pcm[idx++] = (sample.toInt() shr 8 and 0xFF).toByte()
        }
        return pcm
    }

    fun startEngine() {
        if (_isEngineActive.value && audioTrack != null) return
        _isEngineActive.value = true
        _connectionStatus.value = "Sintonizado | Canal Livre"

        if (scope.coroutineContext[Job]?.isActive != true) {
            scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        }

        initWifiMulticast()
        initGlobalSocket()
        initAudioTrack()

        startReceivingLoop()
        startGlobalHeartbeat()
    }

    fun stopEngine() {
        _isEngineActive.value = false
        _isTransmitting.value = false
        _isReceiving.value = false
        _audioLevel.value = 0f
        _connectionStatus.value = "Comunicador Desligado (Standby)"

        stopTransmitting()

        receiveJob?.cancel()
        receiveJob = null
        playbackJob?.cancel()
        playbackJob = null
        heartbeatJob?.cancel()
        heartbeatJob = null

        audioBufferQueue.clear()

        try {
            audioTrack?.stop()
            audioTrack?.release()
            audioTrack = null

            multicastSocket?.leaveGroup(InetAddress.getByName(MULTICAST_IP))
            multicastSocket?.close()
            multicastSocket = null

            multicastLock?.release()
            multicastLock = null

            globalSocket?.close()
            globalSocket = null
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "Erro ao parar comunicador: ${e.message}")
        }
    }

    fun toggleEngine() {
        if (_isEngineActive.value) {
            stopEngine()
        } else {
            startEngine()
        }
    }

    fun setMode(mode: RadioMode) {
        if (!_isEngineActive.value) startEngine()
        if (_currentMode.value == mode) return
        _currentMode.value = mode
        stopTransmitting()

        if (mode == RadioMode.WIFI_LOCAL) {
            _connectionStatus.value = "Rede Wi-Fi Local (Subnet UDP)"
        } else {
            val port = channelPorts[_activeChannel.value] ?: 60001
            _connectionStatus.value = "Rede Global PTT Relay ($globalServerHost:$port)"
        }
    }

    fun setChannel(channel: String) {
        if (!_isEngineActive.value) startEngine()
        _activeChannel.value = channel
        val port = channelPorts[channel] ?: 60001
        _connectionStatus.value = if (_currentMode.value == RadioMode.WIFI_LOCAL) "Canal $channel Ativo" else "Canal $channel ($globalServerHost:$port)"
    }

    private fun initWifiMulticast() {
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            multicastLock = wifiManager.createMulticastLock("TacticalRadioMulticastLock").apply {
                setReferenceCounted(true)
                acquire()
            }
            multicastSocket = MulticastSocket(MULTICAST_PORT).apply {
                reuseAddress = true
                joinGroup(InetAddress.getByName(MULTICAST_IP))
                timeToLive = 32
            }
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "Erro Multicast Wi-Fi: ${e.message}")
        }
    }

    private fun initGlobalSocket() {
        try {
            globalSocket = DatagramSocket().apply {
                reuseAddress = true
            }
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "Erro Global Socket: ${e.message}")
        }
    }

    private fun startGlobalHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive && _isEngineActive.value) {
                if (_currentMode.value == RadioMode.INTERNET_GLOBAL && !_isTransmitting.value) {
                    try {
                        val port = channelPorts[_activeChannel.value] ?: 60001
                        val serverAddr = InetAddress.getByName(globalServerHost)
                        val pingData = ByteArray(9)
                        System.arraycopy(senderIdBytes, 0, pingData, 0, 8)
                        pingData[8] = 0x00 // PING packet

                        val packet = DatagramPacket(pingData, pingData.size, serverAddr, port)
                        globalSocket?.send(packet)
                    } catch (e: Exception) {
                        Log.e("RadioAudioEngine", "Heartbeat error: ${e.message}")
                    }
                }
                delay(4000)
            }
        }
    }

    private fun initAudioTrack() {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                CHANNEL_CONFIG_OUT,
                AUDIO_FORMAT
            )
            val bufferSize = (minBufferSize * 3).coerceAtLeast(4096)

            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AUDIO_FORMAT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(CHANNEL_CONFIG_OUT)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack?.play()
            startPlaybackThread()
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "Erro AudioTrack: ${e.message}")
        }
    }

    fun startTransmitting() {
        if (!_isEngineActive.value) startEngine()
        if (_isTransmitting.value) return

        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            _connectionStatus.value = "Sem permissão de microfone"
            return
        }

        // Tocar Beep Autêntico do Nextel de Início ("PI-PÍP!")
        playPttStartBeep()

        _isTransmitting.value = true
        _connectionStatus.value = if (_currentMode.value == RadioMode.WIFI_LOCAL) "TRANSMITINDO VOZ (WI-FI LOCAL)..." else "TRANSMITINDO VOZ (GLOBAL ONLINE)..."

        recordJob = scope.launch {
            try {
                val minBufferSize = AudioRecord.getMinBufferSize(
                    SAMPLE_RATE,
                    CHANNEL_CONFIG_IN,
                    AUDIO_FORMAT
                )
                val bufferSize = (minBufferSize * 2).coerceAtLeast(2048)

                audioRecord = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    SAMPLE_RATE,
                    CHANNEL_CONFIG_IN,
                    AUDIO_FORMAT,
                    bufferSize
                )

                val audioSessionId = audioRecord?.audioSessionId ?: 0
                if (audioSessionId != 0) {
                    if (NoiseSuppressor.isAvailable()) {
                        noiseSuppressor = NoiseSuppressor.create(audioSessionId)?.apply { enabled = true }
                    }
                    if (AutomaticGainControl.isAvailable()) {
                        automaticGainControl = AutomaticGainControl.create(audioSessionId)?.apply { enabled = true }
                    }
                }

                audioRecord?.startRecording()

                val buffer = ByteArray(bufferSize)
                val channelHeader = _activeChannel.value.toByteArray(Charsets.UTF_8)
                val localGroupAddress = InetAddress.getByName(MULTICAST_IP)

                while (_isTransmitting.value && isActive) {
                    val readBytes = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (readBytes > 0) {
                        val boostedBuffer = applyVolumeBoostAndCalculateLevel(buffer, readBytes)

                        // Estrutura do Pacote de Voz PTT:
                        // [8 bytes SenderID] [1 byte Tamanho Canal] [N bytes Nome Canal] [Dados PCM Voz]
                        val packetSize = 8 + 1 + channelHeader.size + readBytes
                        val packetData = ByteArray(packetSize)

                        System.arraycopy(senderIdBytes, 0, packetData, 0, 8)
                        packetData[8] = channelHeader.size.toByte()
                        System.arraycopy(channelHeader, 0, packetData, 9, channelHeader.size)
                        System.arraycopy(boostedBuffer, 0, packetData, 9 + channelHeader.size, readBytes)

                        if (_currentMode.value == RadioMode.WIFI_LOCAL) {
                            // Envio por Multicast Wi-Fi Subnet
                            val packet = DatagramPacket(packetData, packetData.size, localGroupAddress, MULTICAST_PORT)
                            multicastSocket?.send(packet)
                        } else {
                            // Envio para o Servidor de Relay PTT Global na porta do canal ativo
                            val targetPort = channelPorts[_activeChannel.value] ?: 60001
                            val serverAddr = InetAddress.getByName(globalServerHost)
                            val globalPacket = DatagramPacket(packetData, packetData.size, serverAddr, targetPort)
                            globalSocket?.send(globalPacket)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Erro na transmissão de voz: ${e.message}")
            } finally {
                cleanUpRecording()
            }
        }
    }

    fun stopTransmitting() {
        if (!_isTransmitting.value) return
        _isTransmitting.value = false
        _audioLevel.value = 0f
        _connectionStatus.value = if (_currentMode.value == RadioMode.WIFI_LOCAL) "Sintonizado (Wi-Fi Local)" else "Sintonizado (Global Online)"
        cleanUpRecording()

        // Tocar Roger Beep Autêntico do Nextel de Fim ("PÍP-PI-PÓP!")
        playPttEndBeep()
    }

    private fun cleanUpRecording() {
        try {
            recordJob?.cancel()
            recordJob = null
            noiseSuppressor?.release()
            noiseSuppressor = null
            automaticGainControl?.release()
            automaticGainControl = null
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "Erro ao limpar gravação: ${e.message}")
        }
    }

    private fun startReceivingLoop() {
        receiveJob?.cancel()
        receiveJob = scope.launch {
            val receiveBuffer = ByteArray(4096)
            while (isActive && _isEngineActive.value) {
                try {
                    if (!_isTransmitting.value) {
                        val packet = DatagramPacket(receiveBuffer, receiveBuffer.size)

                        if (_currentMode.value == RadioMode.WIFI_LOCAL) {
                            multicastSocket?.receive(packet)
                        } else {
                            globalSocket?.receive(packet)
                        }

                        if (packet.length > 9) {
                            // Ignorar o próprio pacote transmitido (Filtro Anti-Eco)
                            var isSelfPacket = true
                            for (i in 0 until 8) {
                                if (packet.data[i] != senderIdBytes[i]) {
                                    isSelfPacket = false
                                    break
                                }
                            }

                            if (!isSelfPacket) {
                                val headerLen = packet.data[8].toInt() and 0xFF
                                if (packet.length > 9 + headerLen) {
                                    val channelName = String(packet.data, 9, headerLen, Charsets.UTF_8)
                                    if (channelName == _activeChannel.value) {
                                        val audioLen = packet.length - (9 + headerLen)
                                        val audioData = ByteArray(audioLen)
                                        System.arraycopy(packet.data, 9 + headerLen, audioData, 0, audioLen)

                                        _isReceiving.value = true
                                        calculateAudioLevelFromPcm(audioData, audioLen)

                                        audioBufferQueue.offer(audioData)

                                        while (audioBufferQueue.size > 5) {
                                            audioBufferQueue.poll()
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        delay(50)
                    }
                } catch (e: Exception) {
                    if (isActive && _isEngineActive.value) delay(50)
                }
            }
        }
    }

    private fun startPlaybackThread() {
        playbackJob = scope.launch {
            while (isActive && _isEngineActive.value) {
                val audioData = audioBufferQueue.poll()
                if (audioData != null) {
                    audioTrack?.write(audioData, 0, audioData.size)
                } else {
                    _isReceiving.value = false
                    delay(10)
                }
            }
        }
    }

    private fun applyVolumeBoostAndCalculateLevel(buffer: ByteArray, length: Int): ByteArray {
        val boosted = ByteArray(length)
        var sumSquare = 0.0

        for (i in 0 until length step 2) {
            if (i + 1 < length) {
                val sample = (buffer[i].toInt() and 0xFF) or (buffer[i + 1].toInt() shl 8)
                val shortSample = sample.toShort()

                var boostedSample = (shortSample * VOLUME_BOOST_GAIN).toInt()
                boostedSample = boostedSample.coerceIn(-32768, 32767)

                boosted[i] = (boostedSample and 0xFF).toByte()
                boosted[i + 1] = (boostedSample shr 8 and 0xFF).toByte()

                sumSquare += (boostedSample * boostedSample).toDouble()
            }
        }

        val sampleCount = length / 2
        if (sampleCount > 0) {
            val rms = sqrt(sumSquare / sampleCount)
            val level = (rms / 12000.0).toFloat().coerceIn(0f, 1f)
            _audioLevel.value = level
        }

        return boosted
    }

    private fun calculateAudioLevelFromPcm(buffer: ByteArray, length: Int) {
        var sumSquare = 0.0
        for (i in 0 until length step 2) {
            if (i + 1 < length) {
                val sample = (buffer[i].toInt() and 0xFF) or (buffer[i + 1].toInt() shl 8)
                val shortSample = sample.toShort()
                sumSquare += (shortSample * shortSample).toDouble()
            }
        }
        val sampleCount = length / 2
        if (sampleCount > 0) {
            val rms = sqrt(sumSquare / sampleCount)
            _audioLevel.value = (rms / 12000.0).toFloat().coerceIn(0f, 1f)
        }
    }

    fun release() {
        stopEngine()
        scope.cancel()
    }
}
