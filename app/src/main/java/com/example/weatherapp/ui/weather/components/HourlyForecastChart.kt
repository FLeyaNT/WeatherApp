package com.example.weatherapp.ui.weather.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.util.formatCityTime
import java.text.NumberFormat
import kotlin.math.abs

internal data class ChartSample(val timestamp: Long, val value: Double?)

@Composable
internal fun HourlyForecastChart(
    title: String,
    description: String,
    samples: List<ChartSample>,
    timezone: String,
    scale: ClosedFloatingPointRange<Double>,
    unit: String,
    color: Color,
    bars: Boolean,
    numberFormat: NumberFormat
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall)
            if (samples.none { it.value != null }) {
                Text(stringResource(R.string.no_data), style = MaterialTheme.typography.bodyMedium)
                return@Column
            }

            val first = samples.first().timestamp
            val last = samples.last().timestamp
            var selectedTime by remember(samples) { mutableLongStateOf(first) }
            val selected = samples.firstOrNull { it.timestamp == selectedTime } ?: samples.first()
            val tickValues = listOf(scale.endInclusive, (scale.start + scale.endInclusive) / 2, scale.start)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    Modifier.height(152.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    tickValues.forEach { value ->
                        Text("${numberFormat.format(value)} $unit", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Column(Modifier.weight(1f)) {
                    ChartPlot(samples, selected, scale, color, bars) { selectedTime = it }
                    val ticks = listOf(first, first + (last - first) / 2, last).distinct()
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (ticks.size == 1) Arrangement.Center else Arrangement.SpaceBetween
                    ) {
                        ticks.forEach {
                            Text(formatCityTime(it, timezone), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            val selectedValue = selected.value?.let { "${numberFormat.format(it)} $unit" }
                ?: stringResource(R.string.no_data)
            Text(
                stringResource(R.string.chart_selected, formatCityTime(selected.timestamp, timezone), selectedValue),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ChartPlot(
    samples: List<ChartSample>,
    selected: ChartSample,
    scale: ClosedFloatingPointRange<Double>,
    color: Color,
    bars: Boolean,
    onSelect: (Long) -> Unit
) {
    val start = samples.first().timestamp
    val duration = samples.last().timestamp - start
    val grid = MaterialTheme.colorScheme.outlineVariant
    val marker = MaterialTheme.colorScheme.onSurface
    val onSelectState = rememberUpdatedState(onSelect)
    Canvas(
        Modifier.fillMaxWidth().height(152.dp).pointerInput(samples) {
            detectTapGestures { point ->
                val inset = 7.dp.toPx()
                val width = (size.width - 2 * inset).coerceAtLeast(1f)
                val fraction = ((point.x - inset) / width).coerceIn(0f, 1f)
                val target = start + (duration * fraction).toLong()
                samples.minByOrNull { abs(it.timestamp - target) }?.let { onSelectState.value(it.timestamp) }
            }
        }
    ) {
        val inset = 7.dp.toPx()
        val width = (size.width - 2 * inset).coerceAtLeast(1f)
        val top = inset
        val bottom = size.height - inset
        fun x(time: Long) =
            if (duration == 0L) size.width / 2 else inset + width * ((time - start).toFloat() / duration)
        fun y(value: Double): Float =
            bottom - (bottom - top) * ((value - scale.start) / (scale.endInclusive - scale.start)).toFloat()

        listOf(top, (top + bottom) / 2, bottom).forEach { level ->
            drawLine(grid, Offset(0f, level), Offset(size.width, level), 1.dp.toPx())
        }
        val selectedX = x(selected.timestamp)
        drawLine(marker.copy(alpha = 0.25f), Offset(selectedX, top), Offset(selectedX, bottom), 1.dp.toPx())

        if (bars) {
            val barWidth = minOf(10.dp.toPx(), width * 3600f / duration.coerceAtLeast(3600L) * 0.7f)
            samples.forEach { sample ->
                val value = sample.value ?: return@forEach
                if (value > 0) drawRect(
                    color = if (sample == selected) color else color.copy(alpha = 0.6f),
                    topLeft = Offset(x(sample.timestamp) - barWidth / 2, y(value)),
                    size = Size(barWidth, bottom - y(value))
                )
            }
        } else {
            drawTemperatureLine(samples, color) { sample ->
                sample.value?.let { Offset(x(sample.timestamp), y(it)) }
            }
        }
        selected.value?.let { drawCircle(color, 3.dp.toPx(), Offset(selectedX, y(it))) }
    }
}

private fun DrawScope.drawTemperatureLine(
    samples: List<ChartSample>,
    color: Color,
    offset: (ChartSample) -> Offset?
) {
    samples.zipWithNext().forEach { (left, right) ->
        val a = offset(left)
        val b = offset(right)
        if (a != null && b != null && right.timestamp - left.timestamp == 3600L) {
            drawLine(color, a, b, 2.dp.toPx(), StrokeCap.Round)
        }
    }
    samples.forEach { sample -> offset(sample)?.let { drawCircle(color, 1.5.dp.toPx(), it) } }
}
