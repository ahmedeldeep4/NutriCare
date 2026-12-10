package com.example.nutricare

import android.app.Activity
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nutricare.part1_start.LoginScreen
import com.example.nutricare.part1_start.NutriColors
import com.example.nutricare.part1_start.SignUpScreen
import com.example.nutricare.part1_start.SplashScreen
import com.example.nutricare.part1_start.softShadow
import com.example.nutricare.part2_setup.AddFoodScreen
import com.example.nutricare.part2_setup.ComingSoonScreen
import com.example.nutricare.part2_setup.ForgotPasswordScreen
import com.example.nutricare.part2_setup.GoalSummaryScreen
import com.example.nutricare.part2_setup.MealType
import com.example.nutricare.part2_setup.NewPasswordScreen
import com.example.nutricare.part2_setup.SetupScreen
import com.example.nutricare.part2_setup.TodayScreen
import com.example.nutricare.part2_setup.FoodCatalog
import com.example.nutricare.part3_food.BarcodeScreen
import com.example.nutricare.part3_food.FoodDetailsScreen
import com.example.nutricare.part4_progress.ProfileScreen
import com.example.nutricare.part4_progress.ProgressScreen
import com.example.nutricare.part5_settings.EditProfileScreen
import com.example.nutricare.part5_settings.SettingsScreen
import com.example.nutricare.part6_account.ChangePasswordScreen
import com.example.nutricare.part6_account.DeleteAccountSection
import com.example.nutricare.part6_account.RemindersScreen
import com.example.nutricare.part6_account.RemindersSettingsSection
import com.example.nutricare.part7_support.ContactScreen
import com.example.nutricare.part7_support.HelpScreen
import com.example.nutricare.part7_support.SupportSection
import com.example.nutricare.part7_support.TermsScreen

// ---------------------------------------------------------------
// أسماء الشاشات (Routes) — لحد جزء 2
// ---------------------------------------------------------------
object Routes {
    // جزء 1
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    // جزء 2
    const val FORGOT = "forgot_password"
    const val NEW_PASSWORD = "new_password"        // new_password/{email}
    const val SETUP = "setup"
    // التابات
    const val TODAY = "today"
    const val ADD_FOOD = "add_food"                // add_food?meal=LUNCH
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    // جزء 3
    const val FOOD_DETAILS = "food_details"        // food_details/3?meal=LUNCH
    const val BARCODE = "barcode"                  // barcode?meal=LUNCH
    // جزء 5
    const val SETTINGS = "settings"
    const val EDIT_PROFILE = "edit_profile"
    // جزء 6
    const val CHANGE_PASSWORD = "change_password"
    const val REMINDERS = "reminders"
    // جزء 7
    const val HELP = "help"
    const val CONTACT = "contact"
    const val TERMS = "terms"

    fun newPassword(email: String) = "$NEW_PASSWORD/${Uri.encode(email)}"
    fun addFood(meal: MealType) = "$ADD_FOOD?meal=${meal.name}"
    fun foodDetails(foodId: Int, meal: MealType) = "$FOOD_DETAILS/$foodId?meal=${meal.name}"
    fun barcode(meal: MealType) = "$BARCODE?meal=${meal.name}"
}

// تابات البار اللي تحت
private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(Routes.TODAY, "اليوم", Icons.Outlined.Home),
    BottomTab(Routes.ADD_FOOD, "أضف", Icons.Outlined.AddCircleOutline),
    BottomTab(Routes.PROGRESS, "تقدمي", Icons.AutoMirrored.Outlined.TrendingUp),
    BottomTab(Routes.PROFILE, "حسابي", Icons.Outlined.Person)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // ViewModel واحد متشارك بين كل الشاشات
    val vm: NutriViewModel = viewModel()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ""
    val showBottomBar = bottomTabs.any { currentRoute.startsWith(it.route) }

    // أيقونات الساعة والبطارية: بيضا فوق الأخضر الغامق
    val view = LocalView.current
    val lightIcons = currentRoute == Routes.SPLASH || currentRoute == Routes.LOGIN
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !lightIcons
        }
    }

    fun goToLogin() {
        navController.navigate(Routes.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    Scaffold(
        containerColor = NutriColors.Bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NutriBottomBar(currentRoute = currentRoute, navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // ================= جزء 1 =================
            composable(Routes.SPLASH) {
                SplashScreen(onStart = {
                    val next = when {
                        vm.isLoggedIn && vm.isSetupDone -> Routes.TODAY
                        vm.isLoggedIn -> Routes.SETUP
                        else -> Routes.LOGIN
                    }
                    navController.navigate(next) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                })
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    vm = vm,
                    onLoggedIn = {
                        val next = if (vm.isSetupDone) Routes.TODAY else Routes.SETUP
                        navController.navigate(next) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onSignUp = { navController.navigate(Routes.SIGN_UP) },
                    onForgotPassword = { navController.navigate(Routes.FORGOT) }   // جزء 2 وصّل اللينك
                )
            }
            composable(Routes.SIGN_UP) {
                SignUpScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onSignedUp = {
                        navController.navigate(Routes.SETUP) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            // ================= جزء 2 =================
            composable(Routes.FORGOT) {
                ForgotPasswordScreen(
                    accountExists = { vm.accountExists(it) },
                    onBack = { navController.popBackStack() },
                    // مفيش سيرفر إيميل، فبنروح على طول لشاشة كلمة السر الجديدة
                    onSent = { email -> navController.navigate(Routes.newPassword(email)) }
                )
            }
            composable(
                "${Routes.NEW_PASSWORD}/{email}",
                arguments = listOf(navArgument("email") { type = NavType.StringType })
            ) { entry ->
                NewPasswordScreen(
                    vm = vm,
                    email = entry.arguments?.getString("email") ?: "",
                    onBack = { navController.popBackStack() },
                    onDone = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.SETUP) {
                SetupScreen(vm = vm, onDone = {
                    navController.navigate(Routes.TODAY) {
                        popUpTo(Routes.SETUP) { inclusive = true }
                    }
                })
            }

            // ================= التابات =================
            composable(Routes.TODAY) {
                TodayScreen(
                    vm = vm,
                    onAddToMeal = { meal -> navController.navigate(Routes.addFood(meal)) },
                    onOpenProfile = { navController.navigate(Routes.PROFILE) }
                )
            }
            composable(
                route = "${Routes.ADD_FOOD}?meal={meal}",
                arguments = listOf(navArgument("meal") {
                    type = NavType.StringType
                    defaultValue = MealType.BREAKFAST.name
                })
            ) { entry ->
                val meal = runCatching { MealType.valueOf(entry.arguments?.getString("meal") ?: "") }
                    .getOrDefault(MealType.BREAKFAST)
                AddFoodScreen(
                    vm = vm,
                    initialMeal = meal,
                    onFoodClick = { food, selectedMeal ->                       // جزء 3
                        navController.navigate(Routes.foodDetails(food.id, selectedMeal))
                    },
                    onScanBarcode = { m -> navController.navigate(Routes.barcode(m)) }   // جزء 3
                )
            }

            // ================= جزء 3 =================
            composable(
                route = "${Routes.FOOD_DETAILS}/{foodId}?meal={meal}",
                arguments = listOf(
                    navArgument("foodId") { type = NavType.IntType },
                    navArgument("meal") {
                        type = NavType.StringType
                        defaultValue = MealType.BREAKFAST.name
                    }
                )
            ) { entry ->
                val food = vm.findFood(entry.arguments?.getInt("foodId") ?: 1) ?: FoodCatalog.foods.first()
                val meal = runCatching { MealType.valueOf(entry.arguments?.getString("meal") ?: "") }
                    .getOrDefault(MealType.BREAKFAST)
                FoodDetailsScreen(
                    food = food,
                    initialMeal = meal,
                    isFavorite = vm.isFavorite(food.id),
                    onToggleFavorite = { vm.toggleFavorite(food.id) },
                    onBack = { navController.popBackStack() },
                    onAdd = { quantity, selectedMeal ->
                        vm.addFood(food, quantity, selectedMeal)
                        // نرجع لشاشة اليوم عشان نشوف الأكلة اتضافت
                        navController.navigate(Routes.TODAY) {
                            popUpTo(Routes.TODAY) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = "${Routes.BARCODE}?meal={meal}",
                arguments = listOf(navArgument("meal") {
                    type = NavType.StringType
                    defaultValue = MealType.BREAKFAST.name
                })
            ) { entry ->
                val meal = runCatching { MealType.valueOf(entry.arguments?.getString("meal") ?: "") }
                    .getOrDefault(MealType.BREAKFAST)
                BarcodeScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onFound = { food ->
                        navController.navigate(Routes.foodDetails(food.id, meal)) {
                            popUpTo("${Routes.BARCODE}?meal={meal}") { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.PROGRESS) {
                ProgressScreen(vm = vm)                                         // جزء 4
            }
            composable(Routes.PROFILE) {
                ProfileScreen(                                                  // جزء 4
                    vm = vm,
                    onLogout = {
                        vm.logout()
                        goToLogin()
                    },
                    onSettings = { navController.navigate(Routes.SETTINGS) },         // جزء 5
                    onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },  // جزء 5
                    onReminders = { navController.navigate(Routes.REMINDERS) },         // جزء 6
                    onHelp = { navController.navigate(Routes.HELP) },                   // جزء 7
                    remindersLabel = if (vm.reminders.meals || vm.reminders.water || vm.reminders.weight) "مفعّلة" else "مقفولة"
                )
            }

            // ================= جزء 5 =================
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                    onLogout = {
                        vm.logout()
                        goToLogin()
                    },
                    onChangePassword = { navController.navigate(Routes.CHANGE_PASSWORD) },   // جزء 6
                    remindersSection = {                                                        // جزء 6
                        RemindersSettingsSection(vm, onReminders = { navController.navigate(Routes.REMINDERS) })
                    },
                    supportSection = {                                                          // جزء 7
                        SupportSection(
                            onHelp = { navController.navigate(Routes.HELP) },
                            onContact = { navController.navigate(Routes.CONTACT) },
                            onTerms = { navController.navigate(Routes.TERMS) }
                        )
                    },
                    deleteAccountSection = {                                                    // جزء 6
                        DeleteAccountSection(vm, onDeleted = { goToLogin() })
                    }
                )
            }
            composable(Routes.EDIT_PROFILE) {
                EditProfileScreen(vm = vm, onClose = { navController.popBackStack() })
            }

            // ================= جزء 6 =================
            composable(Routes.CHANGE_PASSWORD) {
                ChangePasswordScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.REMINDERS) {
                RemindersScreen(vm = vm, onBack = { navController.popBackStack() })
            }

            // ================= جزء 7 =================
            composable(Routes.HELP) {
                HelpScreen(
                    onBack = { navController.popBackStack() },
                    onContact = { navController.navigate(Routes.CONTACT) }
                )
            }
            composable(Routes.CONTACT) {
                ContactScreen(vm = vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.TERMS) {
                TermsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

// ---------------------------------------------------------------
// البار اللي تحت: أبيض مدوّر، والتاب المختار عليه Pill أخضر غامق
// ---------------------------------------------------------------
@Composable
private fun NutriBottomBar(currentRoute: String, navController: NavHostController) {
    val barShape = RoundedCornerShape(38.dp)
    Box(
        Modifier
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp, top = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .softShadow(barShape, elevation = 16.dp)
                .background(NutriColors.Surface, barShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            bottomTabs.forEach { tab ->
                val selected = currentRoute.startsWith(tab.route)
                val color = if (selected) Color.White else NutriColors.Muted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (selected) NutriColors.Primary else Color.Transparent)
                        .clickable {
                            if (tab.route == Routes.TODAY) {
                                // اليوم: نقفل أي شاشة مفتوحة فوقه ونرجعله
                                val wentBack = navController.popBackStack(Routes.TODAY, inclusive = false)
                                if (!wentBack) {
                                    navController.navigate(Routes.TODAY) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                    }
                                }
                            } else {
                                // باقي التابات: بتتفتح فوق اليوم، فزرار الرجوع دايماً يرجّع لليوم
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.TODAY)
                                    launchSingleTop = true
                                }
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // الأيقونات من غير قلب (سهم تقدمي يفضل طالع لفوق يمين)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Icon(tab.icon, contentDescription = tab.label, tint = color)
                    }
                    Text(
                        tab.label,
                        color = color,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
