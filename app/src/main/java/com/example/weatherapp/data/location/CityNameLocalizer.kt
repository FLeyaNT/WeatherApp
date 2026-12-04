package com.example.weatherapp.data.location

import com.example.weatherapp.data.repository.CityRepository
import com.example.weatherapp.model.City
import com.example.weatherapp.model.CityLabels
import com.example.weatherapp.model.DefaultCities
import kotlinx.coroutines.CancellationException

class CityNameLocalizer(
    private val cities: CityRepository,
    private val geocoder: ReverseGeocoder
) {
    suspend fun load(city: City, language: String): CityLabels? = try {
        when {
            city.id == DefaultCities.Moscow.id -> null
            city.id == "gps" || city.id.startsWith("coordinates:") ->
                geocoder.resolveLabels(city.latitude, city.longitude, language)
            else -> city.id.toLongOrNull()?.let { cities.localizedLabels(it, language) }
        }
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        null
    }
}
