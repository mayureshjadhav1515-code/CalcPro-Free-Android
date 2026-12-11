package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalcProDatabase
import com.example.data.local.HistoryRepository
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CurrencyFetchResult
import com.example.data.repository.CurrencyRepository
import com.example.data.repository.LiveExchangeRates
import com.example.data.repository.SupportedCurrency
import com.example.di.AppContainer
import com.example.ui.screens.CurrencyConverterScreen
import com.example.ui.theme.CalcProTheme
import com.example.ui.viewmodel.CurrencyViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: CalcProDatabase
    private lateinit var historyRepo: HistoryRepository
    private lateinit var prefsRepo: UserPreferencesRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, CalcProDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        historyRepo = HistoryRepository(db.historyDao())
        prefsRepo = UserPreferencesRepository(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name and Marathi localization resources load properly`() {
        assertEquals("CalcPro", context.getString(R.string.app_name))
        val mrContext = context.withAppLocale(AppLanguage.MARATHI)
        assertEquals("सामान्य कॅल्क्युलेटर", mrContext.getString(R.string.tool_standard))
        assertEquals("सेटिंग्ज", mrContext.getString(R.string.tool_settings))
        assertEquals("चलन कन्व्हर्टर", mrContext.getString(R.string.tool_currency))
    }

    @Test
    fun `room database persists history across reopen`() {
        runBlocking {
            val diskDb1 = Room.databaseBuilder(context, CalcProDatabase::class.java, "test_restart_db")
                .allowMainThreadQueries()
                .build()
            val repo1 = HistoryRepository(diskDb1.historyDao())
            repo1.saveCalculation("Standard", "25 × 4", "100")
            val firstList = repo1.allHistory.first()
            assertEquals(1, firstList.size)
            diskDb1.close()

            // Simulate app restart by reopening the same database file
            val diskDb2 = Room.databaseBuilder(context, CalcProDatabase::class.java, "test_restart_db")
                .allowMainThreadQueries()
                .build()
            val repo2 = HistoryRepository(diskDb2.historyDao())
            val restored = repo2.allHistory.first()
            assertEquals(1, restored.size)
            assertEquals("25 × 4", restored.first().expression)
            assertEquals("100", restored.first().result)
            diskDb2.close()
            context.deleteDatabase("test_restart_db")
        }
    }

    @Test
    fun `datastore persists theme and language preferences`() {
        runBlocking {
            prefsRepo.setThemeMode(AppThemeMode.DARK)
            prefsRepo.setLanguage(AppLanguage.MARATHI)

            val newPrefsInstance = UserPreferencesRepository(context)
            val loaded = newPrefsInstance.preferencesFlow.first()
            assertEquals(AppThemeMode.DARK, loaded.themeMode)
            assertEquals(AppLanguage.MARATHI, loaded.language)

            // Reset back to English & System for other tests
            prefsRepo.setThemeMode(AppThemeMode.SYSTEM)
            prefsRepo.setLanguage(AppLanguage.ENGLISH)
        }
    }

    @Test
    fun `full CUJ standard scientific gst discount unit history theme and language`() {
        val fakeCurrencyRepo = object : CurrencyRepository {
            override suspend fun fetchLiveRates(baseCurrency: SupportedCurrency): CurrencyFetchResult {
                return CurrencyFetchResult.Success(
                    LiveExchangeRates(
                        baseCode = baseCurrency.code,
                        rates = mapOf("INR" to 85.0, "USD" to 1.0, "EUR" to 0.92),
                        lastUpdatedEpochMillis = 1700000000000L,
                        lastUpdatedUtc = null
                    )
                )
            }
        }
        val testContainer = object : AppContainer {
            override val historyRepository = historyRepo
            override val preferencesRepository = prefsRepo
            override val currencyRepository = fakeCurrencyRepo
        }

        composeTestRule.setContent {
            CalcProRoot(appContainer = testContainer)
        }
        composeTestRule.waitForIdle()

        // 1. Home dashboard displays CalcPro and tools
        composeTestRule.onNodeWithTag("card_standard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_scientific").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_gst").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_discount").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_unit").assertExists()
        composeTestRule.onNodeWithTag("card_currency").assertExists()

        // 2. Standard Calculator CUJ: 8 + 7 = 15
        composeTestRule.onNodeWithTag("card_standard").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("key_8").performClick()
        composeTestRule.onNodeWithTag("key_add").performClick()
        composeTestRule.onNodeWithTag("key_7").performClick()
        composeTestRule.onNodeWithTag("key_equals").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calc_result_display").assertTextContains("15")
        composeTestRule.onNodeWithTag("back_button").performClick()
        composeTestRule.waitForIdle()

        // 3. Scientific Calculator CUJ: sin(30) = 0.5
        composeTestRule.onNodeWithTag("card_scientific").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sci_key_sin").performClick()
        composeTestRule.onNodeWithTag("sci_key_3").performClick()
        composeTestRule.onNodeWithTag("sci_key_0").performClick()
        composeTestRule.onNodeWithTag("sci_key_=").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sci_result_display").assertTextContains("0.5")
        composeTestRule.onNodeWithTag("back_button").performClick()
        composeTestRule.waitForIdle()

        // 4. GST Calculator CUJ: 1000 + 18% = 1180.00
        composeTestRule.onNodeWithTag("card_gst").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("gst_result_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gst_final_value").assertTextContains("1180.00")
        composeTestRule.onNodeWithTag("back_button").performClick()
        composeTestRule.waitForIdle()

        // 5. Discount Calculator CUJ: 1000 - 20% = 800.00
        composeTestRule.onNodeWithTag("card_discount").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("discount_final_value").assertTextContains("800.00")
        composeTestRule.onNodeWithTag("back_button").performClick()
        composeTestRule.waitForIdle()

        // 6. Unit Converter CUJ: 1000 m -> 1 km
        composeTestRule.onNodeWithTag("card_unit").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("unit_result_display").assertTextContains("1 km")
        composeTestRule.onNodeWithTag("back_button").performClick()
        composeTestRule.waitForIdle()

        // 7. History screen shows saved Standard & Scientific items
        composeTestRule.onNodeWithTag("card_history").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("= 15").assertIsDisplayed()
        composeTestRule.onNodeWithText("= 0.5").assertIsDisplayed()
        composeTestRule.onNodeWithTag("back_button").performClick()
        composeTestRule.waitForIdle()

        // 8. Settings screen: switch to Dark Theme and Marathi Language
        composeTestRule.onNodeWithTag("card_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_theme_dark").performClick()
        composeTestRule.onNodeWithTag("settings_lang_mr").performClick()
        composeTestRule.waitForIdle()

        // Verify UI switched to Marathi immediately
        composeTestRule.onNodeWithText("सेटिंग्ज").assertIsDisplayed()
        composeTestRule.onNodeWithTag("back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("सामान्य कॅल्क्युलेटर").assertIsDisplayed()

        // Restore English for subsequent tests
        runBlocking {
            prefsRepo.setThemeMode(AppThemeMode.SYSTEM)
            prefsRepo.setLanguage(AppLanguage.ENGLISH)
        }
    }

    @Test
    fun `currency converter shows offline error and recovers on retry`() {
        var shouldFail = true
        val flakyRepo = object : CurrencyRepository {
            override suspend fun fetchLiveRates(baseCurrency: SupportedCurrency): CurrencyFetchResult {
                return if (shouldFail) {
                    CurrencyFetchResult.NetworkError("Offline")
                } else {
                    CurrencyFetchResult.Success(
                        LiveExchangeRates(
                            baseCode = baseCurrency.code,
                            rates = mapOf("INR" to 84.0, "USD" to 1.0),
                            lastUpdatedEpochMillis = 1700000000000L,
                            lastUpdatedUtc = null
                        )
                    )
                }
            }
        }
        val vm = CurrencyViewModel(flakyRepo, historyRepo)

        composeTestRule.setContent {
            CalcProTheme {
                CurrencyConverterScreen(viewModel = vm, onBack = {})
            }
        }
        composeTestRule.waitForIdle()

        // Verify offline card and retry button appear when internet unavailable
        composeTestRule.onNodeWithTag("currency_offline_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("currency_retry_button").performScrollTo().assertIsDisplayed()

        // Flip network back online and tap Retry
        shouldFail = false
        composeTestRule.onNodeWithTag("currency_retry_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Verify live conversion 100 USD -> ₹ 8400.00 INR
        composeTestRule.onNodeWithTag("currency_result_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("currency_result_display").assertTextContains("8400.00 INR", substring = true)
        composeTestRule.onNodeWithTag("currency_rate_display").assertTextContains("1 USD = 84 INR", substring = true)
    }
}
