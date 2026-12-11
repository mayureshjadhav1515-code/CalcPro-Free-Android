package com.example.di

import android.content.Context
import com.example.data.local.CalcProDatabase
import com.example.data.local.HistoryRepository
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.ExchangeRateApiService
import com.example.data.repository.CurrencyRepository
import com.example.data.repository.NetworkCurrencyRepository
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val historyRepository: HistoryRepository
    val preferencesRepository: PreferencesRepository
    val currencyRepository: CurrencyRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database: CalcProDatabase by lazy {
        CalcProDatabase.getInstance(context)
    }

    override val historyRepository: HistoryRepository by lazy {
        HistoryRepository(database.historyDao())
    }

    override val preferencesRepository: PreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }

    private val exchangeRateApiService: ExchangeRateApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ExchangeRateApiService::class.java)
    }

    override val currencyRepository: CurrencyRepository by lazy {
        NetworkCurrencyRepository(exchangeRateApiService)
    }
}
