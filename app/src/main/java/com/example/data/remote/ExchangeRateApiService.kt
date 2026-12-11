package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class ExchangeRateResponse(
    val result: String,
    @Json(name = "base_code") val baseCode: String,
    @Json(name = "time_last_update_unix") val timeLastUpdateUnix: Long?,
    @Json(name = "time_last_update_utc") val timeLastUpdateUtc: String?,
    val rates: Map<String, Double>
)

interface ExchangeRateApiService {
    @GET("v6/latest/{base}")
    suspend fun getLatestRates(@Path("base") baseCurrency: String): ExchangeRateResponse
}
