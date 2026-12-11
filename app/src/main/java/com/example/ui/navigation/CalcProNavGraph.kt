package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.di.AppContainer
import com.example.ui.screens.CurrencyConverterScreen
import com.example.ui.screens.DiscountCalculatorScreen
import com.example.ui.screens.GstCalculatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScientificCalculatorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StandardCalculatorScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.viewmodel.CalculatorViewModel
import com.example.ui.viewmodel.CurrencyViewModel
import com.example.ui.viewmodel.DiscountViewModel
import com.example.ui.viewmodel.GstViewModel
import com.example.ui.viewmodel.HistoryViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UnitConverterViewModel

object CalcProRoutes {
    const val HOME = "home"
    const val STANDARD = "standard"
    const val SCIENTIFIC = "scientific"
    const val GST = "gst"
    const val DISCOUNT = "discount"
    const val UNIT = "unit"
    const val CURRENCY = "currency"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

@Composable
fun CalcProApp(
    appContainer: AppContainer,
    mainViewModel: MainViewModel,
    navController: NavHostController = rememberNavController()
) {
    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
    val latestHistory by mainViewModel.latestHistory.collectAsStateWithLifecycle()
    val historyCount by mainViewModel.historyCount.collectAsStateWithLifecycle()
    val pendingReused by mainViewModel.pendingReusedResult.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = CalcProRoutes.HOME
    ) {
        composable(CalcProRoutes.HOME) {
            HomeScreen(
                latestHistory = latestHistory,
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(CalcProRoutes.STANDARD) {
            val vm: CalculatorViewModel = viewModel(
                factory = CalculatorViewModel.provideFactory(
                    historyRepository = appContainer.historyRepository,
                    preferencesRepository = appContainer.preferencesRepository,
                    toolType = "Standard"
                )
            )
            LaunchedEffect(pendingReused) {
                val reused = mainViewModel.consumeReusedResult()
                if (reused != null) {
                    vm.injectValue(reused)
                }
            }
            StandardCalculatorScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenHistory = { navController.navigate(CalcProRoutes.HISTORY) }
            )
        }

        composable(CalcProRoutes.SCIENTIFIC) {
            val vm: CalculatorViewModel = viewModel(
                factory = CalculatorViewModel.provideFactory(
                    historyRepository = appContainer.historyRepository,
                    preferencesRepository = appContainer.preferencesRepository,
                    toolType = "Scientific"
                )
            )
            LaunchedEffect(pendingReused) {
                val reused = mainViewModel.consumeReusedResult()
                if (reused != null) {
                    vm.injectValue(reused)
                }
            }
            ScientificCalculatorScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenHistory = { navController.navigate(CalcProRoutes.HISTORY) }
            )
        }

        composable(CalcProRoutes.GST) {
            val vm: GstViewModel = viewModel(
                factory = GstViewModel.provideFactory(appContainer.historyRepository)
            )
            GstCalculatorScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(CalcProRoutes.DISCOUNT) {
            val vm: DiscountViewModel = viewModel(
                factory = DiscountViewModel.provideFactory(appContainer.historyRepository)
            )
            DiscountCalculatorScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(CalcProRoutes.UNIT) {
            val vm: UnitConverterViewModel = viewModel(
                factory = UnitConverterViewModel.provideFactory(appContainer.historyRepository)
            )
            UnitConverterScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(CalcProRoutes.CURRENCY) {
            val vm: CurrencyViewModel = viewModel(
                factory = CurrencyViewModel.provideFactory(
                    currencyRepository = appContainer.currencyRepository,
                    historyRepository = appContainer.historyRepository
                )
            )
            CurrencyConverterScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(CalcProRoutes.HISTORY) {
            val vm: HistoryViewModel = viewModel(
                factory = HistoryViewModel.provideFactory(appContainer.historyRepository)
            )
            HistoryScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onReuseResult = { entry ->
                    // Extract clean numeric portion if result includes unit/extra text
                    val numericPart = entry.result.trim().split(" ").firstOrNull() ?: entry.result
                    mainViewModel.queueReusedResult(numericPart)
                    val targetRoute = if (entry.toolType == "Scientific") {
                        CalcProRoutes.SCIENTIFIC
                    } else {
                        CalcProRoutes.STANDARD
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(CalcProRoutes.HOME)
                    }
                }
            )
        }

        composable(CalcProRoutes.SETTINGS) {
            SettingsScreen(
                preferences = preferences,
                historyCount = historyCount,
                onSelectTheme = mainViewModel::setThemeMode,
                onSelectLanguage = mainViewModel::setLanguage,
                onOpenHistory = { navController.navigate(CalcProRoutes.HISTORY) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
