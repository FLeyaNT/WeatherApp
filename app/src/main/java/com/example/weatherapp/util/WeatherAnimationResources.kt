package com.example.weatherapp.util

import androidx.annotation.RawRes
import com.example.weatherapp.R

@RawRes
fun weatherAnimationResource(code: Int, isDay: Boolean): Int = when (code) {
    0 -> if (isDay) R.raw.weather_clear_day else R.raw.weather_clear_night
    1, 2 -> if (isDay) R.raw.weather_partly_cloudy_day else R.raw.weather_partly_cloudy_night
    3 -> R.raw.weather_overcast
    45, 48 -> R.raw.weather_fog
    51, 53, 55 -> R.raw.weather_drizzle
    56, 57, 66, 67 -> R.raw.weather_sleet
    61, 63, 65, 80, 81, 82 -> R.raw.weather_rain
    71, 73, 75, 77, 85, 86 -> R.raw.weather_snow
    95, 97 -> R.raw.weather_thunderstorms
    96, 99 -> R.raw.weather_thunderstorms_rain
    else -> R.raw.weather_thermometer
}
