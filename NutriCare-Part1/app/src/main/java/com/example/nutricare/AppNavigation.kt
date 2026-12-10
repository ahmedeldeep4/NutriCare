package com.example.nutricare

import android.app.Activity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.layout.padding
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nutricare.part1_start.LoginScreen
import com.example.nutricare.part1_start.NutriColors
import com.example.nutricare.part1_start.SignUpScreen
import com.example.nutricare.part1_start.SplashScreen
import com.example.nutricare.part1_start.WelcomeScreen

// ---------------------------------------------------------------
// أسماء الشاشات (Routes) — جزء 1
// ---------------------------------------------------------------
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val WELCOME = "welcome"   // مؤقتة: نقطة التسليم لجزء 2
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val vm: NutriViewModel = viewModel()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ""

    // أيقونات الساعة والبطارية: بيضا فوق الأخضر الغامق (Splash و Login)
    val view = LocalView.current
    val lightIcons = currentRoute == Routes.SPLASH || currentRoute == Routes.LOGIN
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !lightIcons
        }
    }

    Scaffold(
        containerColor = NutriColors.Bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(onStart = {
                    val next = if (vm.isLoggedIn) Routes.WELCOME else Routes.LOGIN
                    navController.navigate(next) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                })
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    vm = vm,
                    onLoggedIn = {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onSignUp = { navController.navigate(Routes.SIGN_UP) }
                )
            }
            composable(Routes.SIGN_UP) {
                SignUpScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onSignedUp = {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.WELCOME) {
                WelcomeScreen(
                    name = vm.firstName,
                    email = vm.email,
                    onLogout = {
                        vm.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
