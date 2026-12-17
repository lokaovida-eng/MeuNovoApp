package com.meunovoapp.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import com.meunovoapp.app.MainActivity
import com.meunovoapp.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.FileInputStream

class NeonVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private var isRunning = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }

        val serverName = intent?.getStringExtra(EXTRA_SERVER_NAME) ?: "Servidor Rápido"
        startVpn(serverName)
        return START_STICKY
    }

    private fun startVpn(serverName: String) {
        if (isRunning) return
        isRunning = true
        _isVpnActive.value = true

        val notification = createNotification(serverName)
        startForeground(NOTIFICATION_ID, notification)

        serviceScope.launch {
            try {
                // Configura interface TUN com allowBypass garantindo acesso continuo a internet
                val builder = Builder()
                builder.setSession("VPN Grátis do Flavinho")
                    .addAddress("10.8.0.2", 24)
                    .addDnsServer("8.8.8.8")
                    .addDnsServer("1.1.1.1")
                    .setMtu(1500)
                    .allowBypass()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    builder.setMetered(false)
                }

                // Isola a propria aplicacao para nao bloquear trafego de rede e permitir conexoes diretas
                try {
                    builder.addDisallowedApplication(packageName)
                } catch (e: Exception) {
                    Log.e("NeonVpnService", "Erro ao desabilitar aplicativo da VPN: ${e.message}")
                }

                vpnInterface = builder.establish()

                // Thread TUN paralela para drenar pacotes e manter conexao de dados do celular online
                launch {
                    runTunProxyLoop()
                }

                var seconds = 0L
                while (isRunning) {
                    delay(1000)
                    seconds++
                    _vpnDurationSeconds.value = seconds
                }
            } catch (e: Exception) {
                Log.e("NeonVpnService", "Erro ao iniciar VPN: ${e.message}")
                stopVpn()
            }
        }
    }

    private fun runTunProxyLoop() {
        val pfd = vpnInterface ?: return
        try {
            val inputStream = FileInputStream(pfd.fileDescriptor)
            val buffer = ByteArray(32767)

            while (isRunning) {
                val length = inputStream.read(buffer)
                if (length <= 0) {
                    Thread.sleep(50)
                }
            }
        } catch (e: Exception) {
            Log.d("NeonVpnService", "Loop TUN finalizado: ${e.message}")
        }
    }

    private fun stopVpn() {
        isRunning = false
        _isVpnActive.value = false
        _vpnDurationSeconds.value = 0L
        try {
            vpnInterface?.close()
            vpnInterface = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        stopVpn()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "VPN Grátis do Flavinho",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Canal de notificação da VPN Grátis do Flavinho"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(serverName: String) =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("VPN Grátis do Flavinho - Conectado")
            .setContentText("Protegido por $serverName")
            .setSmallIcon(R.drawable.ic_vpn_logo)
            .setOngoing(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
            .build()

    companion object {
        const val ACTION_START = "com.meunovoapp.app.action.START_VPN"
        const val ACTION_STOP = "com.meunovoapp.app.action.STOP_VPN"
        const val EXTRA_SERVER_NAME = "extra_server_name"
        private const val CHANNEL_ID = "neon_vpn_channel"
        private const val NOTIFICATION_ID = 1001

        private val _isVpnActive = MutableStateFlow(false)
        val isVpnActive: StateFlow<Boolean> = _isVpnActive.asStateFlow()

        private val _vpnDurationSeconds = MutableStateFlow(0L)
        val vpnDurationSeconds: StateFlow<Long> = _vpnDurationSeconds.asStateFlow()
    }
}
