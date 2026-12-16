package com.meunovoapp.app.model

import com.meunovoapp.app.audio.RadioMode

data class RadioState(
    val radioMode: RadioMode = RadioMode.WIFI_LOCAL,
    val isPttPressed: Boolean = false,
    val isReceivingAudio: Boolean = false,
    val audioLevel: Float = 0f,
    val radioChannel: String = "CH-01 NEON FM",
    val statusMessage: String = "Pronto (Segure PTT ou Botões de Volume para Falar)"
)
