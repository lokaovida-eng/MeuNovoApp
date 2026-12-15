package com.meunovoapp.app.model

import com.meunovoapp.app.audio.RadioMode

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING
}

data class VpnState(
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val selectedServer: VpnServer = VpnServer.getFastestServer(),
    val connectionDurationSeconds: Long = 0,
    val downloadSpeedMbps: Float = 0f,
    val uploadSpeedMbps: Float = 0f,
    val totalBytesDownloaded: Long = 0,
    val totalBytesUploaded: Long = 0,
    val protectionProtocol: String = "WireGuard Neon (AES-256)",
    val radioMode: RadioMode = RadioMode.WIFI_LOCAL,
    val isPttPressed: Boolean = false,
    val isReceivingAudio: Boolean = false,
    val audioLevel: Float = 0f,
    val radioChannel: String = "CH-01 NEON FM",
    val pttStatusMessage: String = "Pronto (Segure Vol+ ou Vol- para Falar)",
    val notesList: List<String> = listOf("Lembrete: Conectar VPN antes da transmissão", "Frequência Rádio: CH-01 NEON FM"),
    val activeNoteText: String = ""
)
