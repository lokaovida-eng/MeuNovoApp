package com.meunovoapp.app.viewmodel

import android.content.Context
import android.content.Intent
import android.net.VpnService
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meunovoapp.app.audio.RadioAudioEngine
import com.meunovoapp.app.audio.RadioMode
import com.meunovoapp.app.model.ConnectionStatus
import com.meunovoapp.app.model.VpnServer
import com.meunovoapp.app.model.VpnState
import com.meunovoapp.app.service.NeonVpnService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class VpnViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VpnState())
    val uiState: StateFlow<VpnState> = _uiState.asStateFlow()

    private val _showServerSheet = MutableStateFlow(false)
    val showServerSheet: StateFlow<Boolean> = _showServerSheet.asStateFlow()

    val availableServers = VpnServer.DEFAULT_LIST
    val radioChannels = listOf("CH-01 NEON FM", "CH-02 PTT GLOBAL", "CH-03 FLAVINHO RADIO", "CH-04 CANAL LADO B")

    private var audioEngine: RadioAudioEngine? = null

    init {
        // Observa o estado da VPN vindo do NeonVpnService
        viewModelScope.launch {
            NeonVpnService.isVpnActive.collect { active ->
                if (active) {
                    _uiState.update { it.copy(status = ConnectionStatus.CONNECTED) }
                    startSpeedSimulation()
                } else if (_uiState.value.status == ConnectionStatus.CONNECTED || _uiState.value.status == ConnectionStatus.DISCONNECTING) {
                    _uiState.update {
                        it.copy(
                            status = ConnectionStatus.DISCONNECTED,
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
                _uiState.update { it.copy(pttStatusMessage = statusMsg) }
            }
        }
    }

    fun setRadioMode(mode: RadioMode) {
        _uiState.update { it.copy(radioMode = mode) }
        audioEngine?.setMode(mode)
    }

    fun prepareVpnIntent(context: Context): Intent? {
        return VpnService.prepare(context)
    }

    fun toggleVpn(context: Context) {
        val currentStatus = _uiState.value.status
        if (currentStatus == ConnectionStatus.DISCONNECTED) {
            connectVpn(context)
        } else if (currentStatus == ConnectionStatus.CONNECTED) {
            disconnectVpn(context)
        }
    }

    fun connectVpn(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(status = ConnectionStatus.CONNECTING) }
            delay(1200)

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
            _uiState.update { it.copy(status = ConnectionStatus.DISCONNECTING) }
            delay(500)
            val intent = Intent(context, NeonVpnService::class.java).apply {
                action = NeonVpnService.ACTION_STOP
            }
            context.startService(intent)
        }
    }

    fun selectServer(server: VpnServer, context: Context) {
        val wasConnected = _uiState.value.status == ConnectionStatus.CONNECTED
        _uiState.update { it.copy(selectedServer = server) }
        _showServerSheet.value = false

        if (wasConnected) {
            disconnectVpn(context)
            viewModelScope.launch {
                delay(800)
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
            var downloaded = _uiState.value.totalBytesDownloaded
            var uploaded = _uiState.value.totalBytesUploaded

            while (_uiState.value.status == ConnectionStatus.CONNECTED) {
                delay(2000)
                val downSpeed = Random.nextFloat() * 45.0f + 15.0f
                val upSpeed = Random.nextFloat() * 20.0f + 5.0f

                downloaded += (downSpeed * 1024 * 250).toLong()
                uploaded += (upSpeed * 1024 * 120).toLong()

                _uiState.update {
                    it.copy(
                        downloadSpeedMbps = downSpeed,
                        uploadSpeedMbps = upSpeed,
                        totalBytesDownloaded = downloaded,
                        totalBytesUploaded = uploaded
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

    fun formatDataSize(bytes: Long): String {
        val mb = bytes / (1024f * 1024f)
        return if (mb >= 1024) {
            String.format("%.2f GB", mb / 1024f)
        } else {
            String.format("%.1f MB", mb)
        }
    }

    fun setPttPressed(pressed: Boolean, context: Context? = null) {
        if (context != null) initAudioEngine(context)
        if (pressed) {
            audioEngine?.startTransmitting()
        } else {
            audioEngine?.stopTransmitting()
        }
        _uiState.update { it.copy(isPttPressed = pressed) }

        if (context != null) {
            updateCoverWidgets(context)
        }
    }

    fun nextRadioChannel(context: Context? = null) {
        if (context != null) initAudioEngine(context)
        val currentIdx = radioChannels.indexOf(_uiState.value.radioChannel)
        val nextIdx = (currentIdx + 1) % radioChannels.size
        val newChannel = radioChannels[nextIdx]
        _uiState.update { it.copy(radioChannel = newChannel) }
        audioEngine?.setChannel(newChannel)

        if (context != null) {
            updateCoverWidgets(context)
        }
    }

    fun updateCoverWidgets(context: Context) {
        try {
            val intent = Intent("com.meunovoapp.app.action.UPDATE_COVER_WIDGET").apply {
                setPackage(context.packageName)
            }
            context.sendBroadcast(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateActiveNoteText(text: String) {
        _uiState.update { it.copy(activeNoteText = text) }
    }

    fun addNote(context: Context? = null) {
        val text = _uiState.value.activeNoteText.trim()
        if (text.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    notesList = listOf(text) + it.notesList,
                    activeNoteText = ""
                )
            }
            if (context != null) {
                updateCoverWidgets(context)
            }
        }
    }

    fun deleteNote(index: Int, context: Context? = null) {
        val currentNotes = _uiState.value.notesList.toMutableList()
        if (index in currentNotes.indices) {
            currentNotes.removeAt(index)
            _uiState.update { it.copy(notesList = currentNotes) }
            if (context != null) {
                updateCoverWidgets(context)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine?.release()
    }
}
