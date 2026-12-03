package com.meunovoapp.app.model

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
    val downloadSpeedKbps: Float = 0f,
    val uploadSpeedKbps: Float = 0f,
    val totalBytesDownloaded: Long = 0,
    val totalBytesUploaded: Long = 0,
    val protectionProtocol: String = "WireGuard Neon (AES-256)"
)
