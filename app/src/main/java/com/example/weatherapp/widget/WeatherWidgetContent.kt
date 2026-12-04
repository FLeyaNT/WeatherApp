package com.example.weatherapp.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.weatherapp.MainActivity
import com.example.weatherapp.R
import com.example.weatherapp.data.local.WeatherWidgetState
import com.example.weatherapp.data.local.WidgetSnapshot
import com.example.weatherapp.model.AppSettings
import com.example.weatherapp.util.weatherDescription
import java.time.ZoneId

private val foreground = ColorProvider(Color(0xFFF4EFFA))
private val secondary = ColorProvider(Color(0xFFC9C3D3))

@Composable
internal fun WeatherWidgetContent(
    state: WeatherWidgetState,
    settings: AppSettings,
    localizedName: String?,
    wide: Boolean
) {
    val context = LocalContext.current.widgetContext(settings)
    val openApp = Intent(context, MainActivity::class.java)
        .setAction(MainActivity.ACTION_SHOW_WEATHER)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    Column(
        modifier = GlanceModifier.fillMaxSize().appWidgetBackground()
            .background(Color(0xFF191B20)).cornerRadius(24.dp)
            .clickable(actionStartActivity(openApp)).padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        WidgetHeader(context, state, localizedName)
        val snapshot = state.snapshot
        if (snapshot == null) {
            Spacer(GlanceModifier.height(10.dp))
            Text(context.getString(if (state.refreshFailed) R.string.widget_load_error else R.string.widget_empty),
                style = widgetTextStyle(14), maxLines = 3)
        } else {
            if (wide) {
                Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    WidgetConditions(context, snapshot, settings, 52.dp, 24, GlanceModifier.defaultWeight())
                    Spacer(GlanceModifier.width(8.dp))
                    WidgetDetails(context, snapshot, settings)
                }
            } else {
                WidgetConditions(context, snapshot, settings, 40.dp, 18)
            }
            Spacer(GlanceModifier.defaultWeight())
            WidgetStatus(context, state, settings)
        }
    }
}

@Composable
private fun WidgetHeader(context: Context, state: WeatherWidgetState, localizedName: String?) {
    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(widgetCityName(context, state.city, localizedName), modifier = GlanceModifier.defaultWeight(),
            style = widgetTextStyle(15), maxLines = 1)
        if (state.city.id == "gps") {
            Image(ImageProvider(R.drawable.ic_location), context.getString(R.string.my_location),
                modifier = GlanceModifier.size(18.dp), colorFilter = ColorFilter.tint(foreground))
        }
        Box(
            modifier = GlanceModifier.width(32.dp).height(28.dp).clickable(actionRunCallback<RefreshWeatherAction>()),
            contentAlignment = Alignment.Center
        ) {
            Image(ImageProvider(R.drawable.ic_refresh), context.getString(R.string.refresh),
                modifier = GlanceModifier.size(20.dp), colorFilter = ColorFilter.tint(foreground))
        }
    }
}

@Composable
private fun WidgetConditions(
    context: Context,
    snapshot: WidgetSnapshot,
    settings: AppSettings,
    iconSize: Dp,
    temperatureSize: Int,
    modifier: GlanceModifier = GlanceModifier.fillMaxWidth()
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Column(GlanceModifier.defaultWeight()) {
            Text(widgetTemperature(snapshot.current.temperatureC, settings),
                style = widgetTextStyle(temperatureSize), maxLines = 1)
            Text(context.getString(weatherDescription(snapshot.current.weatherCode)),
                style = widgetTextStyle(11), maxLines = 1)
        }
        WidgetWeatherIcon(snapshot.current.weatherCode, snapshot.current.isDay, iconSize)
    }
}

@Composable
private fun WidgetDetails(context: Context, snapshot: WidgetSnapshot, settings: AppSettings) {
    Column(GlanceModifier.width(104.dp)) {
        Text(context.getString(R.string.feels_like, widgetTemperature(snapshot.current.feelsLikeC, settings)),
            style = widgetTextStyle(11), maxLines = 1)
        Text(context.getString(R.string.wind, widgetWind(context, snapshot.current.windSpeedMs, settings)),
            style = widgetTextStyle(11), maxLines = 1)
        Text(context.getString(R.string.humidity, snapshot.current.humidityPercent),
            style = widgetTextStyle(11), maxLines = 1)
    }
}

@Composable
private fun WidgetStatus(context: Context, state: WeatherWidgetState, settings: AppSettings) {
    if (state.refreshFailed) {
        Text(context.getString(R.string.widget_refresh_failed), style = widgetTextStyle(11), maxLines = 1)
    }
    state.snapshot?.let { snapshot ->
        val refreshedAt = snapshot.refreshedAt
        val timezone = if (refreshedAt == null) snapshot.timezone else ZoneId.systemDefault().id
        Text(context.getString(
            if (refreshedAt == null) R.string.widget_data_at else R.string.widget_updated_at,
            widgetDataTime(refreshedAt ?: snapshot.current.observedAt, timezone, settings)
        ),
            style = TextStyle(color = secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold), maxLines = 1)
    }
}

private fun widgetTextStyle(size: Int) = TextStyle(
    color = foreground, fontSize = size.sp, fontWeight = FontWeight.Bold
)
