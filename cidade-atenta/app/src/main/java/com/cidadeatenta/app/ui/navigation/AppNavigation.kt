package com.cidadeatenta.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cidadeatenta.app.data.repository.ReportRepository
import com.cidadeatenta.app.ui.screens.home.HomeScreen
import com.cidadeatenta.app.ui.screens.splash.OnboardingScreen
import com.cidadeatenta.app.ui.screens.splash.SplashScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object CreateReport : Screen("create_report")
    object ReportSuccess : Screen("report_success/{protocol}") {
        fun createRoute(protocol: String) = "report_success/$protocol"
    }
    object MyReports : Screen("my_reports")
    object ReportDetail : Screen("report_detail/{id}") {
        fun createRoute(id: String) = "report_detail/$id"
    }
    object PublicMap : Screen("public_map")
    object Settings : Screen("settings")
    object AdminDashboard : Screen("admin_dashboard")
}

@Composable
fun AppNavigation(repository: ReportRepository) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        
        composable(Screen.Splash.route) {
            SplashScreen(onNavigateToOnboarding = {
                navController.navigate(Screen.Onboarding.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(onFinishOnboarding = {
                navController.navigate(Screen.PublicMap.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Home.route) {
            HomeScreen(
                repository = repository,
                onNavigateToCreate = { navController.navigate(Screen.CreateReport.route) },
                onNavigateToMyReports = { navController.navigate(Screen.MyReports.route) },
                onNavigateToMap = { navController.navigate(Screen.PublicMap.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToAdmin = { navController.navigate(Screen.AdminDashboard.route) }
            )
        }

        composable(Screen.CreateReport.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.cidadeatenta.app.ui.screens.report.create.CreateReportViewModel>(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return com.cidadeatenta.app.ui.screens.report.create.CreateReportViewModel(repository) as T
                    }
                }
            )
            com.cidadeatenta.app.ui.screens.report.create.CreateReportScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onReportSuccess = { protocol ->
                    navController.navigate(Screen.ReportSuccess.createRoute(protocol)) {
                        popUpTo(Screen.PublicMap.route)
                    }
                }
            )
        }

        composable(
            route = Screen.ReportSuccess.route,
            arguments = listOf(navArgument("protocol") { type = NavType.StringType })
        ) { backStackEntry ->
            val protocol = backStackEntry.arguments?.getString("protocol") ?: ""
            com.cidadeatenta.app.ui.screens.report.create.ReportSuccessScreen(
                protocol = protocol,
                onNavigateHome = {
                    navController.navigate(Screen.PublicMap.route) {
                        popUpTo(Screen.PublicMap.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.MyReports.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.cidadeatenta.app.ui.screens.report.list.MyReportsViewModel>(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return com.cidadeatenta.app.ui.screens.report.list.MyReportsViewModel(repository) as T
                    }
                }
            )
            com.cidadeatenta.app.ui.screens.report.list.MyReportsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { id -> navController.navigate(Screen.ReportDetail.createRoute(id)) },
                onNavigateToHome = { navController.navigate(Screen.PublicMap.route) { popUpTo(Screen.PublicMap.route) { inclusive = true } } },
                onNavigateToCreate = { navController.navigate(Screen.CreateReport.route) },
                onNavigateToAdmin = { navController.navigate(Screen.AdminDashboard.route) }
            )
        }

        composable(
            route = Screen.ReportDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.cidadeatenta.app.ui.screens.report.detail.ReportDetailViewModel>(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return com.cidadeatenta.app.ui.screens.report.detail.ReportDetailViewModel(repository) as T
                    }
                }
            )
            com.cidadeatenta.app.ui.screens.report.detail.ReportDetailScreen(
                id = id,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PublicMap.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.cidadeatenta.app.ui.screens.map.PublicMapViewModel>(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return com.cidadeatenta.app.ui.screens.map.PublicMapViewModel(repository) as T
                    }
                }
            )
            com.cidadeatenta.app.ui.screens.map.PublicMapScreen(
                viewModel = viewModel,
                onNavigateToCreate = { navController.navigate(Screen.CreateReport.route) },
                onNavigateToMyReports = { navController.navigate(Screen.MyReports.route) },
                onNavigateToAdmin = { navController.navigate(Screen.AdminDashboard.route) }
            )
        }

        composable(Screen.Settings.route) {
            com.cidadeatenta.app.ui.screens.settings.SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminDashboard.route) {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.cidadeatenta.app.ui.screens.admin.dashboard.DashboardViewModel>(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return com.cidadeatenta.app.ui.screens.admin.dashboard.DashboardViewModel(repository) as T
                    }
                }
            )
            com.cidadeatenta.app.ui.screens.admin.dashboard.DashboardScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate(Screen.PublicMap.route) { popUpTo(Screen.PublicMap.route) { inclusive = true } } },
                onNavigateToReports = { navController.navigate(Screen.MyReports.route) },
                onNavigateToCreate = { navController.navigate(Screen.CreateReport.route) },
                onNavigateToProfile = { /* Perfil */ }
            )
        }
    }
}
