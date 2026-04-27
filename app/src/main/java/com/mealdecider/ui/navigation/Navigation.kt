package com.mealdecider.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mealdecider.MealDeciderApp
import com.mealdecider.domain.model.MealType
import com.mealdecider.ui.screens.dishes.*
import com.mealdecider.ui.screens.home.HomeScreen
import com.mealdecider.ui.screens.home.HomeViewModel
import com.mealdecider.ui.screens.onboarding.OnboardingScreen
import com.mealdecider.ui.screens.settings.SettingsScreen
import com.mealdecider.ui.screens.settings.SettingsViewModel
import com.mealdecider.ui.theme.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Dishes : Screen("dishes")
    object AddDish : Screen("add_dish")
    object EditDish : Screen("edit_dish/{dishId}") {
        fun route(dishId: Long) = "edit_dish/$dishId"
    }
    object Settings : Screen("settings")
}

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Dishes, "Dishes", Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
    BottomNavItem(Screen.Settings, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun MealDeciderNavHost(
    modifier: Modifier = Modifier,
    mealTypeOverride: String? = null
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as MealDeciderApp
    val coroutineScope = rememberCoroutineScope()

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val settings = app.settingsRepository.settingsFlow.first()
        startDestination = if (settings.onboardingCompleted) Screen.Home.route else Screen.Onboarding.route
    }

    if (startDestination == null) {
        Box(modifier.background(BackgroundDark)) // splash placeholder
        return
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavItems.any { it.screen.route == currentDestination?.route }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                GlassBottomBar(
                    items = bottomNavItems,
                    currentDestination = currentDestination,
                    onNavigate = { screen ->
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(200)) }
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        coroutineScope.launch {
                            app.settingsRepository.setOnboardingCompleted()
                        }
                        navController.navigate(Screen.AddDish.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                val vm: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(
                        app.dishRepository,
                        app.mealLogRepository,
                        app.settingsRepository,
                        app.suggestDishUseCase
                    )
                )
                LaunchedEffect(mealTypeOverride) {
                    if (mealTypeOverride != null) {
                        vm.setMealType(MealType.fromName(mealTypeOverride))
                    }
                }
                HomeScreen(
                    viewModel = vm,
                    onAddDish = { navController.navigate(Screen.AddDish.route) }
                )
            }

            composable(Screen.Dishes.route) {
                val vm: DishListViewModel = viewModel(
                    factory = DishListViewModel.Factory(app.dishRepository)
                )
                DishListScreen(
                    viewModel = vm,
                    onAddDish = { navController.navigate(Screen.AddDish.route) },
                    onEditDish = { dishId -> navController.navigate(Screen.EditDish.route(dishId)) }
                )
            }

            composable(Screen.AddDish.route) {
                val vm: AddEditDishViewModel = viewModel(
                    factory = AddEditDishViewModel.Factory(app.dishRepository)
                )
                AddEditDishScreen(
                    viewModel = vm,
                    dishId = null,
                    onNavigateUp = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EditDish.route,
                arguments = listOf(navArgument("dishId") { type = NavType.LongType })
            ) { backStackEntry ->
                val dishId = backStackEntry.arguments?.getLong("dishId") ?: return@composable
                val vm: AddEditDishViewModel = viewModel(
                    factory = AddEditDishViewModel.Factory(app.dishRepository)
                )
                AddEditDishScreen(
                    viewModel = vm,
                    dishId = dishId,
                    onNavigateUp = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(app.settingsRepository, context)
                )
                SettingsScreen(viewModel = vm)
            }
        }
    }
}

@Composable
private fun GlassBottomBar(
    items: List<BottomNavItem>,
    currentDestination: androidx.navigation.NavDestination?,
    onNavigate: (Screen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.06f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.25f)
                    )
                ),
                RoundedCornerShape(28.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                val isSelected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
                BottomNavItem(
                    item = item,
                    isSelected = isSelected,
                    onClick = { onNavigate(item.screen) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) AccentOrangeLight else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                tint = if (isSelected) AccentOrange else TextMuted,
                modifier = Modifier.size(22.dp)
            )
            AnimatedVisibility(visible = isSelected) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = AccentOrange
                    )
                )
            }
        }
    }
}
