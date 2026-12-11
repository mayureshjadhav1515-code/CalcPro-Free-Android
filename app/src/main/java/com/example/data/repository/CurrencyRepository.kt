package com.example.data.repository

import com.example.data.remote.ExchangeRateApiService
import java.io.IOException

enum class SupportedCurrency(
    val code: String,
    val symbol: String,
    val displayNameEn: String,
    val displayNameMr: String
) {
    INR("INR", "₹", "Indian Rupee", "भारतीय रुपया"),
    USD("USD", "$", "US Dollar", "अमेरिकन डॉलर"),
    EUR("EUR", "€", "Euro", "युरो"),
    GBP("GBP", "£", "British Pound", "ब्रिटिश पाउंड"),
    AED("AED", "د.إ", "UAE Dirham", "यूएई दिरहम"),
    AUD("AUD", "A$", "Australian Dollar", "ऑस्ट्रेलियन डॉलर"),
    CAD("CAD", "C$", "Canadian Dollar", "कॅनेडियन डॉलर"),
    JPY("JPY", "¥", "Japanese Yen", "जपानी येन"),
    CNY("CNY", "¥", "Chinese Yuan", "चिनी युआन")
}

data class LiveExchangeRates(
    val baseCode: String,
    val rates: Map<String, Double>,
    val lastUpdatedEpochMillis: Long,
    val lastUpdatedUtc: String?
)

sealed interface CurrencyFetchResult {
    data class Success(val data: LiveExchangeRates) : CurrencyFetchResult
    data class NetworkError(val message: String) : CurrencyFetchResult
}

interface CurrencyRepository {
    suspend fun fetchLiveRates(baseCurrency: SupportedCurrency): CurrencyFetchResult
}

class NetworkCurrencyRepository(
    private val apiService: ExchangeRateApiService
) : CurrencyRepository {
    override suspend fun fetchLiveRates(baseCurrency: SupportedCurrency): CurrencyFetchResult {
        return try {
            val response = apiService.getLatestRates(baseCurrency.code)
            if (response.result.equals("success", ignoreCase = true) && response.rates.isNotEmpty()) {
                val epochMillis = (response.timeLastUpdateUnix ?: (System.currentTimeMillis() / 1000L)) * 1000L
                CurrencyFetchResult.Success(
                    LiveExchangeRates(
                        baseCode = response.baseCode,
                        rates = response.rates,
                        lastUpdatedEpochMillis = epochMillis,
                        lastUpdatedUtc = response.timeLastUpdateUtc
                    )
                )
            } else {
                CurrencyFetchResult.NetworkError("Exchange rate service returned invalid data")
            }
        } catch (e: IOException) {
            CurrencyFetchResult.NetworkError(e.localizedMessage ?: "No internet connection")
        } catch (e: Exception) {
            CurrencyFetchResult.NetworkError(e.localizedMessage ?: "Failed to fetch live rates")
        }
    }
}
