package com.example.weatherapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.weatherapp.util.weatherAnimationResource

@Composable
fun AnimatedWeatherIcon(code: Int, isDay: Boolean, modifier: Modifier = Modifier) {
    val resource = weatherAnimationResource(code, isDay)
    Box(modifier) {
        key(resource) {
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(resource))
            composition?.let { loadedComposition ->
                LottieAnimation(
                    composition = loadedComposition,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}
