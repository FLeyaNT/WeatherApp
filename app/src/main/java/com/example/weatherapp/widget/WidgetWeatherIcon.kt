package com.example.weatherapp.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.createBitmap
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.layout.Spacer
import androidx.glance.layout.size
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.LottieDrawable
import com.example.weatherapp.util.weatherAnimationResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun WidgetWeatherIcon(code: Int, isDay: Boolean, size: Dp) {
    val context = LocalContext.current.applicationContext
    val resource = weatherAnimationResource(code, isDay)
    val bitmap = key(resource) {
        val image by produceState<Bitmap?>(null) {
            value = withContext(Dispatchers.IO) {
                val composition = LottieCompositionFactory.fromRawResSync(context, resource).value
                    ?: return@withContext null
                val side = 160
                val frame = createBitmap(side, side)
                LottieDrawable().apply {
                    setComposition(composition)
                    setBounds(0, 0, side, side)
                    progress = 0.35f
                    draw(Canvas(frame))
                }
                frame
            }
        }
        image
    }

    if (bitmap == null) {
        Spacer(GlanceModifier.size(size))
    } else {
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = null,
            modifier = GlanceModifier.size(size)
        )
    }
}
