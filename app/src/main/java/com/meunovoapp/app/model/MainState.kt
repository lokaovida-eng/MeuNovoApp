package com.meunovoapp.app.model

import com.meunovoapp.app.audio.RadioMode

data class MainState(
    // Radio State (Wi-Fi + Internet Global)
    val radioMode: RadioMode = RadioMode.WIFI_LOCAL,
    val isPttPressed: Boolean = false,
    val isReceivingAudio: Boolean = false,
    val audioLevel: Float = 0f,
    val radioChannel: String = "CH-01 NEON FM",
    val radioStatusMessage: String = "Pronto (Segure PTT ou Botões de Volume para Falar)",

    // VPN State (VPN Grátis do Flavinho)
    val vpnStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val selectedServer: VpnServer = VpnServer.getFastestServer(),
    val connectionDurationSeconds: Long = 0,
    val downloadSpeedMbps: Float = 0f,
    val uploadSpeedMbps: Float = 0f,
    val protectionProtocol: String = "WireGuard Neon (AES-256)"
)
