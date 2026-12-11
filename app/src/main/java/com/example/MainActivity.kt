package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.preferences.AppLanguage
import com.example.di.AppContainer
import com.example.ui.navigation.CalcProApp
import com.example.ui.theme.CalcProTheme
import com.example.ui.viewmodel.MainViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as CalcProApplication).container

        setContent {
            CalcProRoot(appContainer = appContainer)
        }
    }
}

@Composable
fun CalcProRoot(appContainer: AppContainer) {
    val mainViewModel: MainViewModel = viewModel(
        factory = MainViewModel.provideFactory(
            preferencesRepository = appContainer.preferencesRepository,
            historyRepository = appContainer.historyRepository
        )
    )
    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()

    LocalizedAppWrapper(language = preferences.language) {
        CalcProTheme(themeMode = preferences.themeMode) {
            CalcProApp(
                appContainer = appContainer,
                mainViewModel = mainViewModel
            )
        }
    }
}

@Composable
fun LocalizedAppWrapper(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val localizedContext = remember(baseContext, baseConfig, language) {
        baseContext.withAppLocale(language)
    }
    val localizedConfig = remember(localizedContext) {
        localizedContext.resources.configuration
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig
    ) {
        content()
    }
}

fun Context.withAppLocale(language: AppLanguage): Context {
    val locale = Locale.forLanguageTag(language.code)
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return createConfigurationContext(config)
}
