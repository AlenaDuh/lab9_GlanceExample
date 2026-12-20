package com.example.glanceexample.glance

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StockAppWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget = StockAppWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        startUpdates(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        PriceDataRepo.update()

        super.onUpdate(
            context,
            appWidgetManager,
            appWidgetIds
        )

        startUpdates(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        stopUpdates()
    }

    companion object {

        private var job: Job? = null

        @Synchronized
        fun startUpdates(context: Context) {
            if (job?.isActive == true) return

            val appContext = context.applicationContext

            job = CoroutineScope(Dispatchers.Default).launch {
                while (isActive) {
                    delay(20000)

                    PriceDataRepo.update()

                    StockAppWidget().updateAll(appContext)
                }
            }
        }

        @Synchronized
        private fun stopUpdates() {
            job?.cancel()
            job = null
        }
    }
}