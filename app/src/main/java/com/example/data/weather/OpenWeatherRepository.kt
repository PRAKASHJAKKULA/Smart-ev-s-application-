package com.example.data.weather

import android.util.Log
import com.example.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface OpenWeatherApiService {
    @GET("data/2.5/weather")
    suspend fun getCurrentWeatherByCity(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): OpenWeatherResponse

    @GET("data/2.5/weather")
    suspend fun getCurrentWeatherByCoords(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): OpenWeatherResponse
}

class OpenWeatherRepository {

    private val apiService: OpenWeatherApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OpenWeatherApiService::class.java)
    }

    suspend fun fetchWeatherAndComputeEvImpact(
        city: String = "Bengaluru",
        baseRangeKm: Int = 110,
        simulatedTempOverride: Double? = null
    ): EvWeatherImpact {
        val apiKey = BuildConfig.OPENWEATHER_API_KEY.trim()
        val isValidKey = apiKey.isNotEmpty() && apiKey != "OPENWEATHER_API_KEY_DEFAULT"

        var response: OpenWeatherResponse? = null
        var isRealApi = false

        if (isValidKey && simulatedTempOverride == null) {
            try {
                response = apiService.getCurrentWeatherByCity(city, apiKey)
                isRealApi = true
            } catch (e: Exception) {
                Log.w("OpenWeatherRepository", "Failed to fetch live OpenWeather API data, using fallback simulator", e)
            }
        }

        val finalTemp = simulatedTempOverride ?: response?.main?.temp ?: 24.5
        val cityName = response?.name ?: city
        val condition = response?.weather?.firstOrNull()?.main ?: when {
            finalTemp < 5.0 -> "Cold Snap / Frost"
            finalTemp > 34.0 -> "Heatwave / Sun"
            finalTemp in 20.0..28.0 -> "Clear & Pleasant"
            else -> "Partly Cloudy"
        }
        val iconCode = response?.weather?.firstOrNull()?.icon ?: when {
            finalTemp < 5.0 -> "13d"
            finalTemp > 34.0 -> "01d"
            else -> "02d"
        }
        val humidity = response?.main?.humidity ?: 62
        val windKmh = (response?.wind?.speed ?: 3.6) * 3.6
        val pressure = response?.main?.pressure ?: 1013
        val feelsLike = response?.main?.feelsLike ?: (finalTemp + 1.2)

        return computeEvRangeImpact(
            cityName = cityName,
            tempCelsius = finalTemp,
            feelsLikeCelsius = feelsLike,
            condition = condition,
            iconCode = iconCode,
            humidityPercent = humidity,
            windSpeedKmh = windKmh,
            pressureHpa = pressure,
            baseRangeKm = baseRangeKm,
            isLiveApi = isRealApi
        )
    }

    fun computeEvRangeImpact(
        cityName: String,
        tempCelsius: Double,
        feelsLikeCelsius: Double,
        condition: String,
        iconCode: String,
        humidityPercent: Int,
        windSpeedKmh: Double,
        pressureHpa: Int,
        baseRangeKm: Int,
        isLiveApi: Boolean
    ): EvWeatherImpact {
        val (impactPct, warningLevel, title, desc, tips, hvacKw) = when {
            tempCelsius < 0.0 -> EvWeatherImpactResult(
                impactPercent = -28,
                warningLevel = EvWeatherWarningLevel.SEVERE_IMPACT,
                title = "Sub-Zero Freeze Alert (-28% Est. Range)",
                desc = "Extreme cold increases Lithium-Ion internal cell resistance and triggers 3.5 kW battery warming & cabin PTC heating.",
                tips = listOf(
                    "Pre-condition cabin & battery thermal loop while connected to AC charger.",
                    "Use seat & handlebar heaters instead of full cabin HVAC to save ~2.0 kW.",
                    "Regenerative braking efficiency reduced until battery reaches 15°C operating temp."
                ),
                hvacKw = 3.5
            )
            tempCelsius in 0.0..10.0 -> EvWeatherImpactResult(
                impactPercent = -16,
                warningLevel = EvWeatherWarningLevel.MODERATE_IMPACT,
                title = "Cold Temperature Impact (-16% Est. Range)",
                desc = "Cool weather increases cabin heating energy consumption and slightly lowers initial regenerative braking yield.",
                tips = listOf(
                    "Pre-heat vehicle prior to departure while plugged in.",
                    "Eco driving mode limits peak acceleration & conserves battery heat balance."
                ),
                hvacKw = 1.8
            )
            tempCelsius in 10.1..18.0 -> EvWeatherImpactResult(
                impactPercent = -6,
                warningLevel = EvWeatherWarningLevel.MODERATE_IMPACT,
                title = "Mild Cooling Draw (-6% Range Impact)",
                desc = "Near ideal conditions. Minor heating penalty with moderate cabin HVAC load.",
                tips = listOf(
                    "Standard driving profile maintains optimal cell longevity.",
                    "Full regen braking efficiency active."
                ),
                hvacKw = 0.6
            )
            tempCelsius in 18.1..28.0 -> EvWeatherImpactResult(
                impactPercent = 0,
                warningLevel = EvWeatherWarningLevel.OPTIMAL,
                title = "Optimal Operating Window (100% Full Range)",
                desc = "Battery chemical efficiency is at peak performance (22°C–25°C core). Zero thermal degradation penalty.",
                tips = listOf(
                    "Maximum energy recovery yield from regenerative braking.",
                    "Ideal weather for long-distance highway cruising."
                ),
                hvacKw = 0.2
            )
            tempCelsius in 28.1..34.0 -> EvWeatherImpactResult(
                impactPercent = -8,
                warningLevel = EvWeatherWarningLevel.MODERATE_IMPACT,
                title = "Warm Weather Cooling Load (-8% Est. Range)",
                desc = "Active battery liquid cooling pump engaged to keep pack below 38°C.",
                tips = listOf(
                    "Park in shaded zones or covered parking when stopped.",
                    "Pre-cool cabin before unplugging from charging station."
                ),
                hvacKw = 1.2
            )
            else -> EvWeatherImpactResult(
                impactPercent = -20,
                warningLevel = EvWeatherWarningLevel.SEVERE_IMPACT,
                title = "Extreme Heat Warning (-20% Est. Range)",
                desc = "High ambient heat forces battery chiller and cabin AC to draw up to 2.8 kW continuously to prevent thermal throttling.",
                tips = listOf(
                    "Avoid high-speed consecutive DC supercharging sessions in peak afternoon heat.",
                    "Active thermal management system running high-rpm cooling fans.",
                    "Keep vehicle plugged in while parked to maintain thermal conditioning."
                ),
                hvacKw = 2.8
            )
        }

        val adjustedRange = (baseRangeKm * (1.0 + (impactPct / 100.0))).toInt().coerceAtLeast(15)

        return EvWeatherImpact(
            cityName = cityName,
            tempCelsius = tempCelsius,
            feelsLikeCelsius = feelsLikeCelsius,
            condition = condition,
            weatherIconCode = iconCode,
            humidityPercent = humidityPercent,
            windSpeedKmh = windSpeedKmh,
            pressureHpa = pressureHpa,
            rangeImpactPercent = impactPct,
            baseRangeKm = baseRangeKm,
            adjustedRangeKm = adjustedRange,
            warningLevel = warningLevel,
            proactiveWarningTitle = title,
            proactiveWarningDesc = desc,
            actionableTips = tips,
            hvacPowerDrawKw = hvacKw,
            isLiveApiData = isLiveApi
        )
    }

    private data class EvWeatherImpactResult(
        val impactPercent: Int,
        val warningLevel: EvWeatherWarningLevel,
        val title: String,
        val desc: String,
        val tips: List<String>,
        val hvacKw: Double
    )
}
