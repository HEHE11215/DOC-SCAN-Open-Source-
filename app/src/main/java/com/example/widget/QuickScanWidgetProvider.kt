package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

/**
 * Lightweight Home Screen Quick-Scan Widget built with classic RemoteViews
 * for instant rendering and low memory usage even on older Android devices.
 */
class QuickScanWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_quick_scan)

        views.setOnClickPendingIntent(
            R.id.widget_btn_scan,
            createActionIntent(context, "com.example.ACTION_QUICK_SCAN", 101)
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_qr,
            createActionIntent(context, "com.example.ACTION_QUICK_QR", 102)
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_tools,
            createActionIntent(context, "com.example.ACTION_QUICK_TOOLS", 103)
        )

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun createActionIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            this.action = action
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
