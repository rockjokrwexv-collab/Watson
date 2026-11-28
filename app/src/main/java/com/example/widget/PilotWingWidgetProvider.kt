package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class PilotWingWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateSingleWidget(context, appWidgetManager, appWidgetId, isOnline = true)
        }
    }

    companion object {
        const val ACTION_OPEN_VOICE = "com.example.ACTION_WIDGET_OPEN_VOICE"

        fun updateAllWidgets(context: Context, isOnline: Boolean) {
            val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
            val componentName = ComponentName(context, PilotWingWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(componentName)
            ids.forEach { id ->
                updateSingleWidget(context, appWidgetManager, id, isOnline)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            isOnline: Boolean
        ) {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_OPEN_VOICE
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_pilot_wing).apply {
                setTextViewText(
                    R.id.widget_status,
                    context.getString(
                        if (isOnline) R.string.widget_scout_ready else R.string.widget_scout_offline
                    )
                )
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
