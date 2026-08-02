package com.example.data.weather

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenWeatherResponse(
    @Json(name = "coord") val coord: Coordinates? = null,
    @Json(name = "weather") val weather: List<WeatherDescription>? = null,
    @Json(name = "main") val main: MainWeather? = null,
    @Json(name = "wind") val wind: Wind? = null,
    @Json(name = "sys") val sys: SysInfo? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "dt") val dt: Long? = null,
    @Json(name = "cod") val cod: Int? = null
)

@JsonClass(generateAdapter = true)
data class Coordinates(
    @Json(name = "lon") val lon: Double? = null,
    @Json(name = "lat") val lat: Double? = null
)

@JsonClass(generateAdapter = true)
data class WeatherDescription(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "main") val main: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "icon") val icon: String? = null
)

@JsonClass(generateAdapter = true)
data class MainWeather(
    @Json(name = "temp") val temp: Double? = null,
    @Json(name = "feels_like") val feelsLike: Double? = null,
    @Json(name = "temp_min") val tempMin: Double? = null,
    @Json(name = "temp_max") val tempMax: Double? = null,
    @Json(name = "pressure") val pressure: Int? = null,
    @Json(name = "humidity") val humidity: Int? = null
)

@JsonClass(generateAdapter = true)
data class Wind(
    @Json(name = "speed") val speed: Double? = null,
    @Json(name = "deg") val deg: Int? = null
)

@JsonClass(generateAdapter = true)
data class SysInfo(
    @Json(name = "country") val country: String? = null,
    @Json(name = "sunrise") val sunrise: Long? = null,
    @Json(name = "sunset") val sunset: Long? = null
)

enum class EvWeatherWarningLevel {
    OPTIMAL,
    MODERATE_IMPACT,
    SEVERE_IMPACT
}

data class EvWeatherImpact(
    val cityName: String,
    val tempCelsius: Double,
    val feelsLikeCelsius: Double,
    val condition: String,
    val weatherIconCode: String,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val pressureHpa: Int,
    val rangeImpactPercent: Int, // e.g. -20% or 0%
    val baseRangeKm: Int,
    val adjustedRangeKm: Int,
    val warningLevel: EvWeatherWarningLevel,
    val proactiveWarningTitle: String,
    val proactiveWarningDesc: String,
    val actionableTips: List<String>,
    val hvacPowerDrawKw: Double,
    val isLiveApiData: Boolean
)
