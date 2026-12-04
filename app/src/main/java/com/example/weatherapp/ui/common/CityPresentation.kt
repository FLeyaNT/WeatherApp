package com.example.weatherapp.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.res.stringResource
import com.example.weatherapp.R
import com.example.weatherapp.model.City
import com.example.weatherapp.model.CityLabels
import com.example.weatherapp.model.DefaultCities
import com.example.weatherapp.data.location.CityNameLocalizer
import com.example.weatherapp.ui.settings.LocalAppSettings

internal val LocalCityNameLocalizer = staticCompositionLocalOf<CityNameLocalizer?> { null }

@Composable
internal fun cityPresentation(city: City): CityLabels {
    if (city.id == DefaultCities.Moscow.id) {
        return CityLabels(stringResource(R.string.moscow), stringResource(R.string.russia))
    }
    val labels = rememberCityLabels(city, LocalAppSettings.current.language.tag, LocalCityNameLocalizer.current)
    val name = labels?.name?.ifBlank { city.name } ?: city.name
    val shownName = if (name == "Моя локация" || name == "My location") {
        stringResource(R.string.my_location)
    } else {
        name
    }
    return CityLabels(shownName, labels?.country?.ifBlank { city.country } ?: city.country)
}

@Composable
internal fun rememberCityLabels(city: City, language: String, localizer: CityNameLocalizer?): CityLabels? =
    key(city, language, localizer) {
        val labels by produceState<CityLabels?>(null) {
            value = localizer?.load(city, language)
        }
        labels
    }
