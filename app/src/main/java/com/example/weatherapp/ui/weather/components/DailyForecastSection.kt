package com.example.weatherapp.ui.weather.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.model.DailyForecast
import com.example.weatherapp.ui.components.DailyForecastHeading
import com.example.weatherapp.ui.components.DailyForecastRow
import com.example.weatherapp.ui.settings.LocalAppSettings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun DailyForecastSection(days: List<DailyForecast>, timezone: String) {
    val language = LocalAppSettings.current.language
    val formatter = remember(language, timezone) {
        DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag(language.tag)).withZone(ZoneId.of(timezone))
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.daily_forecast), style = MaterialTheme.typography.titleLarge)
            if (days.isEmpty()) {
                Text(stringResource(R.string.no_data))
            } else {
                DailyForecastHeading()
                HorizontalDivider()
                days.take(7).forEach { day ->
                    DailyForecastRow(day, formatter.format(Instant.ofEpochSecond(day.timestamp)))
                }
            }
        }
    }
}
