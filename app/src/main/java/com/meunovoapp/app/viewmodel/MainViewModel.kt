package com.meunovoapp.app.viewmodel

import android.content.Context
import android.content.Intent
import android.net.VpnService
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meunovoapp.app.audio.RadioAudioEngine
import com.meunovoapp.app.audio.RadioMode
import com.meunovoapp.app.model.ConnectionStatus
import com.meunovoapp.app.model.MainState
import com.meunovoapp.app.model.VpnServer
import com.meunovoapp.app.service.NeonVpnService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MainState())
    val uiState: StateFlow<MainState> = _uiState.asStateFlow()

    private val _showServerSheet = MutableStateFlow(false)
    val showServerSheet: StateFlow<Boolean> = _showServerSheet.asStateFlow()

    val availableServers = VpnServer.DEFAULT_LIST
    val availableChannels = listOf("CH-01 NEON FM", "CH-02 PTT GLOBAL", "CH-03 FLAVINHO RADIO", "CH-04 CANAL LADO B")

    private var audioEngine: RadioAudioEngine? = null

    init {
        // Observa estado da VPN vindo do NeonVpnService
        viewModelScope.launch {
            NeonVpnService.isVpnActive.collect { active ->
                if (active) {
                    _uiState.update { it.copy(vpnStatus = ConnectionStatus.CONNECTED) }
                    startSpeedSimulation()
                } else if (_uiState.value.vpnStatus == ConnectionStatus.CONNECTED || _uiState.value.vpnStatus == ConnectionStatus.DISCONNECTING) {
                    _uiState.update {
                        it.copy(
                            vpnStatus = ConnectionStatus.DISCONNECTED,
                            downloadSpeedMbps = 0f,
                            uploadSpeedMbps = 0f,
                            connectionDurationSeconds = 0
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            NeonVpnService.vpnDurationSeconds.collect { duration ->
                _uiState.update { it.copy(connectionDurationSeconds = duration) }
            }
        }
    }

    // Audio Engine Controls
    fun initAudioEngine(context: Context) {
        if (audioEngine != null) return
        val engine = RadioAudioEngine(context.applicationContext)
        audioEngine = engine

        viewModelScope.launch {
            engine.isTransmitting.collect { transmitting ->
                _uiState.update { it.copy(isPttPressed = transmitting) }
            }
        }

        viewModelScope.launch {
            engine.isReceiving.collect { receiving ->
                _uiState.update { it.copy(isReceivingAudio = receiving) }
            }
        }

        viewModelScope.launch {
            engine.audioLevel.collect { level ->
                _uiState.update { it.copy(audioLevel = level) }
            }
        }

        viewModelScope.launch {
            engine.connectionStatus.collect { statusMsg ->
                _uiState.update { it.copy(radioStatusMessage = statusMsg) }
            }
        }
    }

    fun setRadioMode(mode: RadioMode) {
        _uiState.update { it.copy(radioMode = mode) }
        audioEngine?.setMode(mode)
    }

    fun setPttPressed(pressed: Boolean, context: Context? = null) {
        if (context != null) initAudioEngine(context)
        if (pressed) {
            audioEngine?.startTransmitting()
        } else {
            audioEngine?.stopTransmitting()
        }
        _uiState.update { it.copy(isPttPressed = pressed) }
    }

    fun selectChannel(channel: String) {
        _uiState.update { it.copy(radioChannel = channel) }
        audioEngine?.setChannel(channel)
    }

    fun nextRadioChannel(context: Context? = null) {
        if (context != null) initAudioEngine(context)
        val currentIdx = availableChannels.indexOf(_uiState.value.radioChannel)
        val nextIdx = (currentIdx + 1) % availableChannels.size
        val newChannel = availableChannels[nextIdx]
        selectChannel(newChannel)
    }

    // VPN Controls
    fun prepareVpnIntent(context: Context): Intent? {
        return VpnService.prepare(context)
    }

    fun toggleVpn(context: Context) {
        val currentStatus = _uiState.value.vpnStatus
        if (currentStatus == ConnectionStatus.DISCONNECTED) {
            connectVpn(context)
        } else if (currentStatus == ConnectionStatus.CONNECTED) {
            disconnectVpn(context)
        }
    }

    fun connectVpn(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(vpnStatus = ConnectionStatus.CONNECTING) }
            delay(1000)

            val intent = Intent(context, NeonVpnService::class.java).apply {
                action = NeonVpnService.ACTION_START
                putExtra(NeonVpnService.EXTRA_SERVER_NAME, _uiState.value.selectedServer.name)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    fun disconnectVpn(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(vpnStatus = ConnectionStatus.DISCONNECTING) }
            delay(400)
            val intent = Intent(context, NeonVpnService::class.java).apply {
                action = NeonVpnService.ACTION_STOP
            }
            context.startService(intent)
        }
    }

    fun selectServer(server: VpnServer, context: Context) {
        val wasConnected = _uiState.value.vpnStatus == ConnectionStatus.CONNECTED
        _uiState.update { it.copy(selectedServer = server) }
        _showServerSheet.value = false

        if (wasConnected) {
            disconnectVpn(context)
            viewModelScope.launch {
                delay(600)
                connectVpn(context)
            }
        }
    }

    fun openServerSheet() {
        _showServerSheet.value = true
    }

    fun closeServerSheet() {
        _showServerSheet.value = false
    }

    private fun startSpeedSimulation() {
        viewModelScope.launch {
            while (_uiState.value.vpnStatus == ConnectionStatus.CONNECTED) {
                delay(2000)
                val downSpeed = Random.nextFloat() * 45.0f + 15.0f
                val upSpeed = Random.nextFloat() * 20.0f + 5.0f

                _uiState.update {
                    it.copy(
                        downloadSpeedMbps = downSpeed,
                        uploadSpeedMbps = upSpeed
                    )
                }
            }
        }
    }

    fun formatDuration(totalSeconds: Long): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine?.release()
    }
}
