/*
    LibrePods - AirPods liberated from Apple’s ecosystem
    Copyright (C) 2025 LibrePods contributors

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

package me.kavishdevar.librepods.presentation.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.data.app.LibrePodsIntents
import me.kavishdevar.librepods.services.LibrePodsService

class NoiseControlWidget : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.listening_mode_widget)

            fun bindButton(viewId: Int, mode: Int) {
                val intent = Intent(context, LibrePodsService::class.java).apply {
                    action = LibrePodsIntents.ACTION_SET_ANC_MODE
                    // Android ignores extras when matching PendingIntents.
                    identifier = "widget:$appWidgetId"
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                    putExtra(LibrePodsIntents.Extras.ANC_MODE, mode)
                }
                views.setOnClickPendingIntent(
                    viewId,
                    PendingIntent.getForegroundService(
                        context, mode, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            }

            bindButton(R.id.widget_off_button, 1)
            bindButton(R.id.widget_transparency_button, 3)
            bindButton(R.id.widget_adaptive_button, 4)
            bindButton(R.id.widget_anc_button, 2)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
