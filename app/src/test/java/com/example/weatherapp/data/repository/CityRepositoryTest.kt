package com.example.weatherapp.data.repository

import com.example.weatherapp.data.remote.dto.CityDto
import com.example.weatherapp.data.remote.dto.CitySearchDto
import com.example.weatherapp.data.remote.interfaces.GeocodingApi
import com.example.weatherapp.model.CityLabels
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CityRepositoryTest {
    @Test
    fun savedCityIdResolvesNamesInBothLanguages() = runTest {
        val api = TokyoGeocodingApi()
        val repository = CityRepository(api)
        val city = repository.search("Токио", "ru").single()

        assertEquals(CityLabels("Tokyo", "Japan"), repository.localizedLabels(city.id.toLong(), "en"))
        assertEquals(CityLabels("Токио", "Япония"), repository.localizedLabels(city.id.toLong(), "ru"))
        assertEquals("1850147", city.id)
        assertEquals(listOf(1850147L to "en"), api.lookups)
    }

    @Test
    fun russianQueryInEnglishUsesTheSameCityIdAndEnglishLabels() = runTest {
        val api = TokyoGeocodingApi()
        val city = CityRepository(api).search("Токио", "en").single()

        assertEquals(listOf("en", "ru"), api.searchLanguages)
        assertEquals(listOf(1850147L to "en"), api.lookups)
        assertEquals("1850147", city.id)
        assertEquals("Tokyo", city.name)
        assertEquals("Japan", city.country)
    }

    private class TokyoGeocodingApi : GeocodingApi {
        val lookups = mutableListOf<Pair<Long, String>>()
        val searchLanguages = mutableListOf<String>()

        override suspend fun searchCities(query: String, count: Int, language: String): CitySearchDto {
            searchLanguages += language
            return CitySearchDto(if (language == "ru") listOf(tokyo("Токио")) else emptyList())
        }

        override suspend fun getCity(id: Long, language: String): CityDto {
            lookups += id to language
            return tokyo(if (language == "ru") "Токио" else "Tokyo")
        }

        private fun tokyo(name: String) = CityDto(1850147L, name, null, 35.6895, 139.69171, "JP")
    }
}
