package com.example.weatherapp.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import com.example.weatherapp.di.AppContainer
import com.example.weatherapp.ui.common.rememberCityLabels
import kotlinx.coroutines.flow.first

class WeatherWidget : GlanceAppWidget() {
    override val stateDefinition = null

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val provider = AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId)?.provider
        val wide = provider?.className == WideWeatherWidgetReceiver::class.java.name
        val container = AppContainer(context)
        val initialState = container.widgetStorage.state.first()
        val initialSettings = container.settingsStorage.settings.first()
        provideContent {
            val state by container.widgetStorage.state.collectAsState(initialState)
            val settings by container.settingsStorage.settings.collectAsState(initialSettings)
            val labels = rememberCityLabels(state.city, settings.language.tag, container.cityNameLocalizer)
            WeatherWidgetContent(state, settings, labels?.name, wide)
        }
    }
}
