package com.example.weatherapp.ui.components

import com.example.weatherapp.ui.settings.temperatureRangeText

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.model.DailyForecast

@Composable
internal fun DailyForecastHeading() {
    val style = MaterialTheme.typography.labelMedium
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    DailyForecastColumns(
        date = { Text(stringResource(R.string.daily_column_date), it, color = color, style = style) },
        temperature = {
            Text(stringResource(R.string.daily_column_temperature), it, color = color,
                style = style, textAlign = TextAlign.Center)
        },
        precipitation = {
            Text(stringResource(R.string.daily_column_precipitation), it, color = color,
                style = style, textAlign = TextAlign.End)
        }
    )
}

@Composable
fun DailyForecastRow(
    day: DailyForecast,
    dateLabel: String
) {
    DailyForecastColumns(
        date = { Text(dateLabel, modifier = it, maxLines = 1) },
        temperature = {
            Text(
                temperatureRangeText(day.minTemperatureC, day.maxTemperatureC),
                modifier = it,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        },
        precipitation = {
            PrecipitationProbability(
                probability = day.precipitationProbability,
                weatherCode = day.weatherCode,
                modifier = it,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End)
            )
        }
    )
}

@Composable
private fun DailyForecastColumns(
    date: @Composable (Modifier) -> Unit,
    temperature: @Composable (Modifier) -> Unit,
    precipitation: @Composable (Modifier) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 36.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        date(Modifier.weight(1f))
        temperature(Modifier.weight(1.18f))
        precipitation(Modifier.weight(1.1f))
    }
}
