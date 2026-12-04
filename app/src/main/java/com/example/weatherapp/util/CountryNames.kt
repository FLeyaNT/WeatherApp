package com.example.weatherapp.util

import java.util.Locale

internal fun localizedCountry(code: String?, fallback: String?, language: String): String {
    val region = code?.takeIf { it.length == 2 && it.all { c -> c in 'A'..'Z' || c in 'a'..'z' } }
    val country = region?.let {
        Locale.Builder().setRegion(it).build().getDisplayCountry(Locale.forLanguageTag(language))
            .takeIf { name -> name.isNotBlank() && !name.equals(it, ignoreCase = true) }
    }
    return country ?: fallback.orEmpty()
}
