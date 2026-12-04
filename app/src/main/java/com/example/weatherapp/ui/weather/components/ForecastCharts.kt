package com.example.weatherapp.ui.weather.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.example.weatherapp.R
import com.example.weatherapp.model.HourlyForecast
import com.example.weatherapp.model.TemperatureUnit
import com.example.weatherapp.ui.settings.LocalAppSettings
import com.example.weatherapp.util.temperatureValue
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

@Composable
internal fun TemperatureForecastChart(hours: List<HourlyForecast>, timezone: String) {
    val unit = LocalAppSettings.current.temperature
    val values = remember(hours, unit) {
        hours.map { hour ->
            ChartSample(hour.timestamp, temperatureValue(hour.temperatureC, unit).takeIf(Double::isFinite))
        }
    }
    val temperatures = values.mapNotNull(ChartSample::value)
    val lower = temperatures.minOrNull()?.let { floor(it / 5) * 5 } ?: 0.0
    val upper = temperatures.maxOrNull()?.let { ceil(it / 5) * 5 } ?: 5.0
    val suffix = if (unit == TemperatureUnit.CELSIUS) "°C" else "°F"

    HourlyForecastChart(
        title = stringResource(R.string.chart_temperature),
        description = stringResource(R.string.chart_temperature_hint),
        samples = values,
        timezone = timezone,
        scale = lower..maxOf(upper, lower + 5),
        unit = suffix,
        color = MaterialTheme.colorScheme.primary,
        bars = false,
        numberFormat = chartNumberFormat()
    )
}

@Composable
internal fun PrecipitationForecastChart(hours: List<HourlyForecast>, timezone: String) {
    val values = remember(hours) {
        hours.map { hour ->
            ChartSample(hour.timestamp, hour.precipitationMm?.takeIf { it.isFinite() && it >= 0 })
        }
    }
    val peak = values.mapNotNull(ChartSample::value).maxOrNull() ?: 0.0
    val upper = if (peak == 0.0) 1.0 else ceil(peak * 10) / 10

    HourlyForecastChart(
        title = stringResource(R.string.chart_precipitation),
        description = stringResource(R.string.chart_precipitation_hint),
        samples = values,
        timezone = timezone,
        scale = 0.0..upper,
        unit = stringResource(R.string.chart_mm),
        color = MaterialTheme.colorScheme.tertiary,
        bars = true,
        numberFormat = chartNumberFormat()
    )
}

@Composable
private fun chartNumberFormat(): NumberFormat {
    val language = LocalAppSettings.current.language
    return remember(language) {
        NumberFormat.getNumberInstance(Locale.forLanguageTag(language.tag)).apply {
            maximumFractionDigits = 2
        }
    }
}
