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
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.sqrt

enum class RadioMode {
    WIFI_LOCAL,
    INTERNET_GLOBAL
}

class RadioAudioEngine(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // State Flows
    private val _isTransmitting = MutableStateFlow(false)
    val isTransmitting: StateFlow<Boolean> = _isTransmitting.asStateFlow()

    private val _isReceiving = MutableStateFlow(false)
    val isReceiving: StateFlow<Boolean> = _isReceiving.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f) // 0.0f to 1.0f for Visualizer
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _currentMode = MutableStateFlow(RadioMode.WIFI_LOCAL)
    val currentMode: StateFlow<RadioMode> = _currentMode.asStateFlow()

    private val _activeChannel = MutableStateFlow("CH-01 NEON FM")
    val activeChannel: StateFlow<String> = _activeChannel.asStateFlow()

    private val _connectionStatus = MutableStateFlow("Pronto")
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
    private val VOLUME_BOOST_GAIN = 2.8f // Software Gain Booster for crystal clear audio

    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var noiseSuppressor: NoiseSuppressor? = null
    private var automaticGainControl: AutomaticGainControl? = null

    private var recordJob: Job? = null
    private var receiveJob: Job? = null
    private var playbackJob: Job? = null
    private var globalStreamJob: Job? = null

    // Jitter buffer queue for smooth audio playback without choppiness
    private val audioBufferQueue = ConcurrentLinkedQueue<ByteArray>()

    // Global Internet Radio Stream URLs
    val globalChannels = mapOf(
        "CH-01 NEON FM" to "https://stream.zeno.fm/f3wvbbqmdg8uv",
        "CH-02 PTT GLOBAL" to "udp_global_relay",
        "CH-03 FLAVINHO RADIO" to "https://stream.zeno.fm/0r0xa792kwzuv",
        "CH-04 CANAL LADO B" to "https://stream.zeno.fm/4vbe9x5zkwzuv"
    )

    private var mediaPlayer: MediaPlayer? = null

    init {
        initWifiMulticast()
        initAudioTrack()
        startReceivingLoop()
    }

    fun setMode(mode: RadioMode) {
        if (_currentMode.value == mode) return
        _currentMode.value = mode
        stopTransmitting()
        stopGlobalStream()

        if (mode == RadioMode.WIFI_LOCAL) {
            _connectionStatus.value = "Conectado à Rede Wi-Fi Local"
            startReceivingLoop()
        } else {
            _connectionStatus.value = "Conectado à Rede Global de Rádio"
            playGlobalChannelStream(_activeChannel.value)
        }
    }

    fun setChannel(channel: String) {
        _activeChannel.value = channel
        if (_currentMode.value == RadioMode.INTERNET_GLOBAL) {
            playGlobalChannelStream(channel)
        }
    }

    private fun initWifiMulticast() {
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            multicastLock = wifiManager.createMulticastLock("NeonRadioMulticastLock").apply {
                setReferenceCounted(true)
                acquire()
            }
            multicastSocket = MulticastSocket(MULTICAST_PORT).apply {
                joinGroup(InetAddress.getByName(MULTICAST_IP))
                timeToLive = 32
            }
        } catch (e: Exception) {
            Log.e("RadioAudioEngine", "Erro ao inicializar Multicast Wi-Fi: ${e.message}")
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
            Log.e("RadioAudioEngine", "Erro ao inicializar AudioTrack: ${e.message}")
        }
    }

    fun startTransmitting() {
        if (_isTransmitting.value) return

        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            _connectionStatus.value = "Sem permissão de microfone"
            return
        }

        _isTransmitting.value = true
        _connectionStatus.value = "Transmitindo Áudio..."

        stopGlobalStream()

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

                        val packetData = ByteArray(channelHeader.size + 1 + readBytes)
                        packetData[0] = channelHeader.size.toByte()
                        System.arraycopy(channelHeader, 0, packetData, 1, channelHeader.size)
                        System.arraycopy(boostedBuffer, 0, packetData, 1 + channelHeader.size, readBytes)

                        val packet = DatagramPacket(packetData, packetData.size, groupAddress, MULTICAST_PORT)
                        multicastSocket?.send(packet)
                    }
                }
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Erro durante transmissão de áudio: ${e.message}")
            } finally {
                cleanUpRecording()
            }
        }
    }

    fun stopTransmitting() {
        if (!_isTransmitting.value) return
        _isTransmitting.value = false
        _audioLevel.value = 0f
        _connectionStatus.value = if (_currentMode.value == RadioMode.WIFI_LOCAL) "Pronto (Wi-Fi Local)" else "Pronto (Internet Global)"
        cleanUpRecording()

        if (_currentMode.value == RadioMode.INTERNET_GLOBAL) {
            playGlobalChannelStream(_activeChannel.value)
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
            while (isActive) {
                try {
                    if (!_isTransmitting.value) {
                        val packet = DatagramPacket(receiveBuffer, receiveBuffer.size)
                        multicastSocket?.receive(packet)

                        if (packet.length > 2) {
                            val headerLen = packet.data[0].toInt()
                            if (packet.length > headerLen + 1) {
                                val channelName = String(packet.data, 1, headerLen, Charsets.UTF_8)
                                if (channelName == _activeChannel.value) {
                                    val audioLen = packet.length - (1 + headerLen)
                                    val audioData = ByteArray(audioLen)
                                    System.arraycopy(packet.data, 1 + headerLen, audioData, 0, audioLen)

                                    _isReceiving.value = true
                                    calculateAudioLevelFromPcm(audioData, audioLen)

                                    audioBufferQueue.offer(audioData)

                                    while (audioBufferQueue.size > 5) {
                                        audioBufferQueue.poll()
                                    }
                                }
                            }
                        }
                    } else {
                        delay(100)
                    }
                } catch (e: Exception) {
                    if (isActive) delay(50)
                }
            }
        }
    }

    private fun startPlaybackThread() {
        playbackJob = scope.launch {
            while (isActive) {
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
        val streamUrl = globalChannels[channel] ?: return
        if (streamUrl == "udp_global_relay") return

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
                        start()
                        _isReceiving.value = true
                        _connectionStatus.value = "Sintonizado na Rádio Global 🌍"
                    }
                    setOnErrorListener { _, _, _ ->
                        _connectionStatus.value = "Erro de conexão com Rádio Global"
                        true
                    }
                    prepareAsync()
                }
            } catch (e: Exception) {
                Log.e("RadioAudioEngine", "Erro ao conectar stream global: ${e.message}")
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
        stopTransmitting()
        stopGlobalStream()
        receiveJob?.cancel()
        playbackJob?.cancel()
        scope.cancel()

        try {
            multicastSocket?.leaveGroup(InetAddress.getByName(MULTICAST_IP))
            multicastSocket?.close()
            multicastLock?.release()

            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
