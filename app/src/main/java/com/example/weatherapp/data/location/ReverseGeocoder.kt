package com.example.weatherapp.data.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import com.example.weatherapp.model.City
import com.example.weatherapp.model.CityLabels
import com.example.weatherapp.util.localizedCountry
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

class ReverseGeocoder(context: Context) {

    private val context = context.applicationContext

    suspend fun resolve(location: Location, language: String = "ru"): City {
        val labels = resolveLabels(location.latitude, location.longitude, language)
        return City(
            id = "gps",
            name = labels?.name ?: if (language == "en") "My location" else "Моя локация",
            country = labels?.country.orEmpty(),
            latitude = location.latitude,
            longitude = location.longitude
        )
    }

    suspend fun resolveLabels(latitude: Double, longitude: Double, language: String): CityLabels? {
        val address = try {
            findAddress(latitude, longitude, language)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        } ?: return null

        return CityLabels(
            name = address.locality
                ?: address.subAdminArea
                ?: address.adminArea
                ?: if (language == "en") "My location" else "Моя локация",
            country = localizedCountry(address.countryCode, address.countryName, language)
        )
    }

    private suspend fun findAddress(
        latitude: Double,
        longitude: Double,
        language: String
    ): Address? {
        if (!Geocoder.isPresent()) return null

        return withTimeoutOrNull(3_000L.milliseconds) {
            suspendCancellableCoroutine { continuation ->
                val geocoder = Geocoder(
                    context,
                    Locale.forLanguageTag(language)
                )

                geocoder.getFromLocation(
                    latitude,
                    longitude,
                    1,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(
                            addresses: MutableList<Address>
                        ) {
                            if (continuation.isActive) {
                                continuation.resume(
                                    addresses.firstOrNull()
                                )
                            }
                        }

                        override fun onError(
                            errorMessage: String?
                        ) {
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }
                    }
                )
            }
        }
    }
}
