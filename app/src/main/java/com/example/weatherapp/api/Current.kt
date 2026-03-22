package com.example.weatherapp.api

/**
 * Subset of WeatherAPI "current" object. Gson ignores extra JSON fields.
 * Types must match the API (numbers are not strings).
 */
data class Current(
    val temp_c: Double,
    val temp_f: Double,
    val condition: Condition,
    val humidity: Int,
    val feelslike_c: Double,
    val wind_kph: Double,
    val last_updated: String
)
