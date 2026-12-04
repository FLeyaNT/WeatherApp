package com.example.weatherapp.data.repository

import androidx.collection.LruCache
import com.example.weatherapp.data.remote.dto.CityDto
import com.example.weatherapp.data.remote.interfaces.GeocodingApi
import com.example.weatherapp.model.City
import com.example.weatherapp.model.CityLabels
import com.example.weatherapp.util.localizedCountry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class CityRepository(
    private val api: GeocodingApi
) {
    private val names = LruCache<Pair<Long, String>, CityLabels>(128)
    private val nameRequests = Semaphore(4)

    suspend fun search(query: String, language: String = "ru"): List<City> {
        val direct = searchInLanguage(query, language)
        if (direct.isNotEmpty()) return direct.map { it.toCity(it.labels(language)) }

        // Индекс поиска зависит от языка. Например, «Токио» может находиться только в RU.
        val alternate = if (language == "ru") "en" else "ru"
        return coroutineScope {
            searchInLanguage(query, alternate).map { dto ->
                async {
                    val labels = try {
                        localizedLabels(dto.id, language)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) {
                        null
                    }
                    dto.toCity(labels ?: dto.labels(language))
                }
            }.awaitAll()
        }
    }

    suspend fun localizedLabels(id: Long, language: String): CityLabels? {
        val key = id to language
        names.get(key)?.let { return it }
        return nameRequests.withPermit {
            names.get(key) ?: api.getCity(id, language)
                .takeIf { it.id == id && it.name.isNotBlank() }
                ?.labels(language)
                ?.also { names.put(key, it) }
        }
    }

    private suspend fun searchInLanguage(query: String, language: String): List<CityDto> =
        api.searchCities(query = query, language = language).results.orEmpty()
            .distinctBy { it.id }
            .onEach { names.put(it.id to language, it.labels(language)) }

    private fun CityDto.labels(language: String) =
        CityLabels(name, localizedCountry(countryCode, country, language))

    private fun CityDto.toCity(labels: CityLabels) =
        City(id.toString(), labels.name, labels.country, latitude, longitude)
}
