package com.quran.app.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quran.app.data.api.RetrofitClient
import com.quran.app.data.local.PreferencesManager
import com.quran.app.data.local.QuranDatabase
import com.quran.app.data.repository.QuranRepository
import com.quran.app.ui.detail.SurahDetailScreen
import com.quran.app.ui.detail.SurahDetailViewModel
import com.quran.app.ui.home.HomeScreen
import com.quran.app.ui.home.HomeViewModel
import com.quran.app.ui.quran.QuranScreen
import com.quran.app.ui.quran.QuranViewModel

sealed class Screen(val route: String) {
    object Home   : Screen("home")
    object Quran  : Screen("quran")
    object Detail : Screen("detail/{surahNumber}/{surahName}") {
        fun createRoute(number: Int, name: String) = "detail/$number/${name.replace("/", "-")}"
    }
}

@Composable
fun QuranNavGraph(context: Context) {
    val navController = rememberNavController()

    // ── Shared dependencies ────────────────────────────────────────────────
    val db           = remember { QuranDatabase.getInstance(context) }
    val prefs        = remember { PreferencesManager(context) }
    val repository   = remember { QuranRepository(RetrofitClient.alQuranService, db.bookmarkDao()) }

    NavHost(
        navController    = navController,
        startDestination = Screen.Home.route,
    ) {
        // ── Home ────────────────────────────────────────────────────────
        composable(Screen.Home.route) {
            val vm: HomeViewModel = viewModel()
            HomeScreen(
                viewModel          = vm,
                onNavigateToQuran  = { navController.navigate(Screen.Quran.route) },
            )
        }

        // ── Quran list ──────────────────────────────────────────────────
        composable(Screen.Quran.route) {
            val vm: QuranViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(c: Class<T>): T =
                        QuranViewModel(repository) as T
                }
            )
            QuranScreen(
                viewModel    = vm,
                onSurahClick = { surah ->
                    navController.navigate(
                        Screen.Detail.createRoute(surah.number, surah.englishName)
                    )
                }
            )
        }

        // ── Surah detail ────────────────────────────────────────────────
        composable(
            route     = Screen.Detail.route,
            arguments = listOf(
                navArgument("surahNumber") { type = NavType.IntType },
                navArgument("surahName")   { type = NavType.StringType },
            )
        ) { backStack ->
            val surahNumber = backStack.arguments?.getInt("surahNumber") ?: 1
            val surahName   = backStack.arguments?.getString("surahName") ?: ""
            val vm: SurahDetailViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(c: Class<T>): T =
                        SurahDetailViewModel(repository, prefs, context.applicationContext) as T
                }
            )
            SurahDetailScreen(
                viewModel   = vm,
                surahNumber = surahNumber,
                surahName   = surahName,
                onBack      = { navController.popBackStack() }
            )
        }
    }
}
