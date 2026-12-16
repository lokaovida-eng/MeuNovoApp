package com.meunovoapp.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meunovoapp.app.audio.RadioAudioEngine
import com.meunovoapp.app.audio.RadioMode
import com.meunovoapp.app.model.RadioState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RadioViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RadioState())
    val uiState: StateFlow<RadioState> = _uiState.asStateFlow()

    val availableChannels = listOf("CH-01 NEON FM", "CH-02 PTT GLOBAL", "CH-03 FLAVINHO RADIO", "CH-04 CANAL LADO B")

    private var audioEngine: RadioAudioEngine? = null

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
                _uiState.update { it.copy(statusMessage = statusMsg) }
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

    override fun onCleared() {
        super.onCleared()
        audioEngine?.release()
    }
}
