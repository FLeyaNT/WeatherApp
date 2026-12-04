package com.example.weatherapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CityDto(
    val id: Long,
    val name: String,
    val country: String?,
    val latitude: Double,
    val longitude: Double,
    @SerializedName("country_code") val countryCode: String? = null
)
