package com.meunovoapp.app.viewmodel

import android.content.Context
import android.content.Intent
import android.net.VpnService
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
                            downloadSpeedKbps = 0f,
                            uploadSpeedKbps = 0f,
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
            delay(1200) // Simula handshake rápido Neon WireGuard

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
            // Reconecta no novo servidor ("conectar a outra VPN")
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
                val downSpeed = Random.nextFloat() * 45.0f + 15.0f // 15 a 60 Mbps
                val upSpeed = Random.nextFloat() * 20.0f + 5.0f   // 5 a 25 Mbps

                downloaded += (downSpeed * 1024 * 250).toLong()
                uploaded += (upSpeed * 1024 * 120).toLong()

                _uiState.update {
                    it.copy(
                        downloadSpeedKbps = downSpeed,
                        uploadSpeedKbps = upSpeed,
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
}
