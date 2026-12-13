package com.meunovoapp.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.meunovoapp.app.MainActivity
import com.meunovoapp.app.R
import com.meunovoapp.app.service.NeonVpnService

class CoverWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == ACTION_TOGGLE_VPN) {
            val isVpnActive = NeonVpnService.isVpnActive.value
            val vpnIntent = Intent(context, NeonVpnService::class.java).apply {
                this.action = if (isVpnActive) NeonVpnService.ACTION_STOP else NeonVpnService.ACTION_START
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(vpnIntent)
            } else {
                context.startService(vpnIntent)
            }
            updateAllWidgets(context)
        } else if (action == ACTION_TOGGLE_PTT || action == ACTION_UPDATE_COVER_WIDGET || action == "com.samsung.android.widget.action.COVER_DISPLAY") {
            updateAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_TOGGLE_VPN = "com.meunovoapp.app.action.TOGGLE_VPN"
        const val ACTION_TOGGLE_PTT = "com.meunovoapp.app.action.TOGGLE_PTT"
        const val ACTION_UPDATE_COVER_WIDGET = "com.meunovoapp.app.action.UPDATE_COVER_WIDGET"

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, CoverWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_cover_screen)

            val isVpnActive = NeonVpnService.isVpnActive.value

            if (isVpnActive) {
                views.setTextViewText(R.id.widget_status_text, "VPN CONECTADA • CRIPTOGRAFADO")
                views.setTextViewText(R.id.widget_label_vpn, "DESCONECTAR")
            } else {
                views.setTextViewText(R.id.widget_status_text, "DESCONECTADO • SEGURE VOL+ PARA FALAR")
                views.setTextViewText(R.id.widget_label_vpn, "LIGAR VPN")
            }

            // PendingIntent para ligar/desligar VPN no Widget
            val vpnIntent = Intent(context, CoverWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_VPN
            }
            val vpnPendingIntent = PendingIntent.getBroadcast(
                context,
                101,
                vpnIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_vpn, vpnPendingIntent)

            // PendingIntent para abrir MainActivity no Cover Display da Samsung Z Flip 5
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                addCategory("com.samsung.android.intent.category.COVER_LAUNCHER")
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                102,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_open_app, openAppPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_btn_ptt, openAppPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
