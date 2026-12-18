package com.meunovoapp.app.model

import com.meunovoapp.app.audio.RadioMode

data class MainState(
    val radioMode: RadioMode = RadioMode.WIFI_LOCAL,
    val radioChannel: String = "CH-01 MILITAR",
    val radioStatusMessage: String = "Sintonizado e Pronto",
    val isPttPressed: Boolean = false,
    val isReceivingAudio: Boolean = false,
    val audioLevel: Float = 0f,
    val isCh5Unlocked: Boolean = false,
    val showPasswordDialog: Boolean = false,
    val globalServerIp: String = "radio-ptt-relay-server.onrender.com",
    val showServerIpDialog: Boolean = false
)
