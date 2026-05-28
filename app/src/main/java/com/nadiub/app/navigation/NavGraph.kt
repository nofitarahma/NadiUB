package com.nadiub.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nadiub.app.data.local.SessionManager
import com.nadiub.app.ui.screen.DetailUmkmScreen
import com.nadiub.app.ui.screen.HomeScreen
import com.nadiub.app.ui.screen.LoginScreen
import com.nadiub.app.ui.screen.ProfileScreen
import com.nadiub.app.ui.screen.RegisterScreen
import com.nadiub.app.ui.viewmodel.AuthViewModel
import com.nadiub.app.ui.viewmodel.ProductViewModel
import com.nadiub.app.ui.viewmodel.ProfileViewModel
import com.nadiub.app.ui.viewmodel.ReviewViewModel
import com.nadiub.app.ui.viewmodel.ServiceViewModel
import com.nadiub.app.ui.viewmodel.UmkmViewModel
import com.nadiub.app.ui.viewmodel.ViewModelFactory

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL_UMKM = "detail_umkm/{umkmId}"
    const val PROFILE = "profile"

    fun detailUmkm(umkmId: String) = "detail_umkm/$umkmId"
}

@Composable
fun NavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val factory = remember { ViewModelFactory(sessionManager) }

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val umkmViewModel: UmkmViewModel = viewModel(factory = factory)
    val productViewModel: ProductViewModel = viewModel(factory = factory)
    val serviceViewModel: ServiceViewModel = viewModel(factory = factory)
    val reviewViewModel: ReviewViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)

    val startDestination = remember {
        if (sessionManager.isLoggedIn()) Routes.HOME else Routes.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onLoginSuccess = {
                    // Clear profil lama, load profil baru
                    profileViewModel.clearProfile()
                    profileViewModel.loadProfile()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    // Clear profil lama, load profil baru
                    profileViewModel.clearProfile()
                    profileViewModel.loadProfile()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                umkmViewModel = umkmViewModel,
                onNavigateToDetail = { umkmId ->
                    navController.navigate(Routes.detailUmkm(umkmId))
                },
                onNavigateToProfile = {
                    navController.navigate(Routes.PROFILE)
                }
            )
        }

        composable(Routes.DETAIL_UMKM) { backStackEntry ->
            val umkmId = backStackEntry.arguments?.getString("umkmId") ?: ""
            DetailUmkmScreen(
                umkmId = umkmId,
                umkmViewModel = umkmViewModel,
                productViewModel = productViewModel,
                serviceViewModel = serviceViewModel,
                reviewViewModel = reviewViewModel,
                sessionManager = sessionManager,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = profileViewModel,
                onLogout = {
                    profileViewModel.clearProfile()
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}