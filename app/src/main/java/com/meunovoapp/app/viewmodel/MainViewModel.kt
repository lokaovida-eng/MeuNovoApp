package com.meunovoapp.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meunovoapp.app.audio.RadioAudioEngine
import com.meunovoapp.app.audio.RadioMode
import com.meunovoapp.app.model.MainState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MainState())
    val uiState: StateFlow<MainState> = _uiState.asStateFlow()

    private var audioEngine: RadioAudioEngine? = null

    val availableChannels = listOf(
        "CH-01 MILITAR",
        "CH-02 TÁTICO",
        "CH-03 OPERAÇÕES",
        "CH-04 COMANDO",
        "CH-05 VIP 🔒"
    )

    fun initAudioEngine(context: Context) {
        if (audioEngine == null) {
            audioEngine = RadioAudioEngine(context.applicationContext).apply {
                globalServerHost = _uiState.value.globalServerIp
            }
            observeAudioEngine()
        }
    }

    private fun observeAudioEngine() {
        audioEngine?.let { engine ->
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
                engine.connectionStatus.collect { status ->
                    _uiState.update { it.copy(radioStatusMessage = status) }
                }
            }
        }
    }

    fun setRadioMode(mode: RadioMode) {
        _uiState.update { it.copy(radioMode = mode) }
        audioEngine?.setMode(mode)
    }

    fun setGlobalServerIp(ip: String) {
        val cleanIp = ip.trim()
        if (cleanIp.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    globalServerIp = cleanIp,
                    showServerIpDialog = false,
                    radioStatusMessage = "Servidor Global: $cleanIp"
                )
            }
            audioEngine?.globalServerHost = cleanIp
        }
    }

    fun showServerIpDialog() {
        _uiState.update { it.copy(showServerIpDialog = true) }
    }

    fun dismissServerIpDialog() {
        _uiState.update { it.copy(showServerIpDialog = false) }
    }

    fun selectChannel(channel: String) {
        if (channel.contains("CH-05") && !_uiState.value.isCh5Unlocked) {
            _uiState.update { it.copy(showPasswordDialog = true) }
        } else {
            _uiState.update { it.copy(radioChannel = channel) }
            audioEngine?.setChannel(channel)
        }
    }

    fun verifyCh5Password(password: String): Boolean {
        return if (password.trim() == "xxt") {
            _uiState.update {
                it.copy(
                    isCh5Unlocked = true,
                    showPasswordDialog = false,
                    radioChannel = "CH-05 VIP 🔒",
                    radioStatusMessage = "Canal VIP CH-05 Desbloqueado!"
                )
            }
            audioEngine?.setChannel("CH-05 VIP 🔒")
            true
        } else {
            false
        }
    }

    fun dismissPasswordDialog() {
        _uiState.update { it.copy(showPasswordDialog = false) }
    }

    fun nextRadioChannel(context: Context) {
        val currentIndex = availableChannels.indexOf(_uiState.value.radioChannel)
        val nextIndex = (currentIndex + 1) % availableChannels.size
        val nextChannel = availableChannels[nextIndex]
        selectChannel(nextChannel)
    }

    fun setPttPressed(isPressed: Boolean, context: Context) {
        initAudioEngine(context)
        if (isPressed) {
            audioEngine?.startTransmitting()
        } else {
            audioEngine?.stopTransmitting()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine?.release()
        audioEngine = null
    }
}
