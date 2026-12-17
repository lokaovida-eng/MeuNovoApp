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

    private val _connectionStatus = MutableStateFlow("Sintonizado e Pronto")
    val connectionStatus: StateFlow<String> = _connectionStatus.asStateFlow()

    // Wi-Fi Multicast Socket & Lock
    private var multicastSocket: MulticastSocket? = null
    private var multicastLock: WifiManager.MulticastLock? = null
    private val MULTICAST_IP = "239.255.255.250"
    private val MULTICAST_PORT = 9999

    // Audio Engine Constants (16kHz Mono 16-bit PCM for low latency voice)
    private val SAMPLE_RATE = 16000
    private val CHANNEL_CONFIG_IN = AudioFormat.CHANNEL_IN_MONO
    private val CHANNEL_CONFIG_OUT = AudioFormat.CHANNEL_OUT_MONO
    private val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    private val VOLUME_BOOST_GAIN = 2.5f

    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var noiseSuppressor: NoiseSuppressor? = null
    private var automaticGainControl: AutomaticGainControl? = null
    private var toneGenerator: ToneGenerator? = null

    private var recordJob: Job? = null
    private var receiveJob: Job? = null
    private var playbackJob: Job? = null
    private var globalStreamJob: Job? = null

    private val audioBufferQueue = ConcurrentLinkedQueue<ByteArray>()

    val globalChannels = mapOf(
        "CH-01 MILITAR" to "https://stream.zeno.fm/f3wvbbqmdg8uv",
        "CH-02 TÁTICO" to "https://stream.zeno.fm/0r0xa792kwzuv",
        "CH-03 OPERAÇÕES" to "https://stream.zeno.fm/4vbe9x5zkwzuv",
        "CH-04 COMANDO" to "https://stream.zeno.fm/f3wvbbqmdg8uv",
        "CH-05 VIP 🔒" to "https://stream.zeno.fm/0r0xa792kwzuv"
    )

    private var mediaPlayer: MediaPlayer? = null

    init {
        initToneGenerator()
        startEngine()
    }

    private fun initToneGenerator() {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "ToneGenerator init exception: ${e.message}")
        }
    }

    fun playPttStartBeep() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
        } catch (e: Exception) {
            playSynthesizedTone(1200, 70)
        }
    }

    fun playPttEndBeep() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 100)
        } catch (e: Exception) {
            playSynthesizedTone(800, 80)
        }
    }

    private fun playSynthesizedTone(frequencyHz: Int, durationMs: Long) {
        scope.launch {
            try {
                val numSamples = (durationMs * SAMPLE_RATE / 1000).toInt()
                val buffer = ByteArray(numSamples * 2)
                for (i in 0 until numSamples) {
                    val angle = 2.0 * Math.PI * i / (SAMPLE_RATE / frequencyHz.toDouble())
                    val sample = (sin(angle) * 20000).toInt().toShort()
                    buffer[i * 2] = (sample.toInt() and 0xFF).toByte()
                    buffer[i * 2 + 1] = (sample.toInt() shr 8 and 0xFF).toByte()
                }
                audioTrack?.write(buffer, 0, buffer.size)
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Tone synth error: ${e.message}")
            }
        }
    }

    fun startEngine() {
        if (_isEngineActive.value && audioTrack != null) return
        _isEngineActive.value = true
        _connectionStatus.value = "Sintonizado e Pronto"

        if (scope.coroutineContext[Job]?.isActive != true) {
            scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        }

        initWifiMulticast()
        initAudioTrack()

        if (_currentMode.value == RadioMode.WIFI_LOCAL) {
            startReceivingLoop()
        } else {
            playGlobalChannelStream(_activeChannel.value)
        }
    }

    fun stopEngine() {
        _isEngineActive.value = false
        _isTransmitting.value = false
        _isReceiving.value = false
        _audioLevel.value = 0f
        _connectionStatus.value = "Rádio Desligado (Standby)"

        stopTransmitting()
        stopGlobalStream()

        receiveJob?.cancel()
        receiveJob = null
        playbackJob?.cancel()
        playbackJob = null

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
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "Erro ao parar motor de rádio: ${e.message}")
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
        stopGlobalStream()

        if (mode == RadioMode.WIFI_LOCAL) {
            _connectionStatus.value = "Rede Wi-Fi Local (Subnet)"
            startReceivingLoop()
        } else {
            _connectionStatus.value = "Rede Global Internet"
            playGlobalChannelStream(_activeChannel.value)
        }
    }

    fun setChannel(channel: String) {
        if (!_isEngineActive.value) startEngine()
        _activeChannel.value = channel
        if (_currentMode.value == RadioMode.INTERNET_GLOBAL) {
            playGlobalChannelStream(channel)
        }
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

        playPttStartBeep()

        _isTransmitting.value = true
        _connectionStatus.value = "TRANSMITINDO VOOZ..."

        if (mediaPlayer?.isPlaying == true) {
            try {
                mediaPlayer?.pause()
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Erro ao pausar mediaPlayer: ${e.message}")
            }
        }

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

                val groupAddress = InetAddress.getByName(MULTICAST_IP)
                val buffer = ByteArray(bufferSize)
                val channelHeader = _activeChannel.value.toByteArray(Charsets.UTF_8)

                while (_isTransmitting.value && isActive) {
                    val readBytes = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (readBytes > 0) {
                        val boostedBuffer = applyVolumeBoostAndCalculateLevel(buffer, readBytes)

                        // Packet Header: [8 bytes Sender ID] [1 byte channel len] [N bytes channel name] [PCM Data]
                        val packetSize = 8 + 1 + channelHeader.size + readBytes
                        val packetData = ByteArray(packetSize)

                        System.arraycopy(senderIdBytes, 0, packetData, 0, 8)
                        packetData[8] = channelHeader.size.toByte()
                        System.arraycopy(channelHeader, 0, packetData, 9, channelHeader.size)
                        System.arraycopy(boostedBuffer, 0, packetData, 9 + channelHeader.size, readBytes)

                        val packet = DatagramPacket(packetData, packetData.size, groupAddress, MULTICAST_PORT)
                        multicastSocket?.send(packet)
                    }
                }
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Erro gravação: ${e.message}")
            } finally {
                cleanUpRecording()
            }
        }
    }

    fun stopTransmitting() {
        if (!_isTransmitting.value) return
        _isTransmitting.value = false
        _audioLevel.value = 0f
        _connectionStatus.value = if (_currentMode.value == RadioMode.WIFI_LOCAL) "Sintonizado (Wi-Fi Local)" else "Sintonizado (Internet Global)"
        cleanUpRecording()

        playPttEndBeep()

        if (_currentMode.value == RadioMode.INTERNET_GLOBAL && _isEngineActive.value) {
            try {
                if (mediaPlayer != null) {
                    mediaPlayer?.start()
                } else {
                    playGlobalChannelStream(_activeChannel.value)
                }
            } catch (e: Exception) {
                playGlobalChannelStream(_activeChannel.value)
            }
        }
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
                        multicastSocket?.receive(packet)

                        if (packet.length > 9) {
                            // Verify Sender ID to ignore self-packets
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

    private fun playGlobalChannelStream(channel: String) {
        stopGlobalStream()
        if (!_isEngineActive.value) return
        val streamUrl = globalChannels[channel] ?: return

        globalStreamJob = scope.launch {
            try {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(streamUrl)
                    setOnPreparedListener {
                        if (_isEngineActive.value && !_isTransmitting.value) {
                            start()
                            _isReceiving.value = true
                            _connectionStatus.value = "Sintonizado na Rádio Global 🌍"
                        }
                    }
                    setOnErrorListener { _, _, _ ->
                        _connectionStatus.value = "Tentando Conectar Rádio Global..."
                        true
                    }
                    prepareAsync()
                }
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Erro stream global: ${e.message}")
            }
        }
    }

    private fun stopGlobalStream() {
        globalStreamJob?.cancel()
        globalStreamJob = null
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _isReceiving.value = false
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
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "Tone release: ${e.message}")
        }
        stopEngine()
        scope.cancel()
    }
}
