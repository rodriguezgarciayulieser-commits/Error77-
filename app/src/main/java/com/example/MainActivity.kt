package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.prefs.ThemeMode
import com.example.ui.AppViewModel
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.BlockCalcScreen
import com.example.ui.screens.BudgetDetailScreen
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.CalculatorsHubScreen
import com.example.ui.screens.FloorCalcScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KnowledgeScreen
import com.example.ui.screens.MaterialsCalcScreen
import com.example.ui.screens.MortarCalcScreen
import com.example.ui.screens.PaintCalcScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.RoomDesignerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WallCalcScreen
import com.example.ui.theme.ConstruyeIATheme
import com.example.ui.theme.Orange100
import com.example.ui.theme.Orange700

private data class BottomNavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomDestinations = listOf(
    BottomNavDest("home", "Inicio", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomNavDest("calculators", "Cálculos", Icons.Rounded.Calculate, Icons.Outlined.Calculate),
    BottomNavDest("projects", "Proyectos", Icons.Rounded.Folder, Icons.Outlined.Folder),
    BottomNavDest("assistant", "Asistente", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    BottomNavDest("settings", "Ajustes", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            ConstruyeIATheme(darkTheme = darkTheme) {
                ConstruyeIANavApp(vm = vm)
            }
        }
    }
}

@Composable
private fun ConstruyeIANavApp(vm: AppViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    val settings by vm.settings.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val calculations by vm.calculations.collectAsStateWithLifecycle()
    val budgets by vm.budgets.collectAsStateWithLifecycle()
    val budgetItems by vm.budgetItems.collectAsStateWithLifecycle()
    val designs by vm.roomDesigns.collectAsStateWithLifecycle()
    val tasks by vm.workTasks.collectAsStateWithLifecycle()

    val showBottomBar = bottomDestinations.any { it.route == currentRoute }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    bottomDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = {
                                Text(
                                    text = dest.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Orange700,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = Orange100,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_${dest.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(navController = navController, startDestination = "home") {
                composable("home") {
                    HomeScreen(
                        projects = projects,
                        tasks = tasks,
                        calculationsCount = calculations.size,
                        budgetsCount = budgets.size,
                        currency = settings.currency,
                        onNavigate = { route ->
                            if (bottomDestinations.any { it.route == route }) {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } else {
                                navController.navigate(route)
                            }
                        }
                    )
                }

                composable("calculators") {
                    CalculatorsHubScreen(
                        recentCalculations = calculations,
                        onNavigate = { navController.navigate(it) },
                        onDeleteCalculation = vm::deleteCalculation
                    )
                }

                composable("calc_materials") {
                    MaterialsCalcScreen(
                        settings = settings,
                        projects = projects,
                        onBack = { navController.popBackStack() },
                        onSave = { vm.saveCalculation(it) }
                    )
                }

                composable("calc_wall") {
                    WallCalcScreen(
                        settings = settings,
                        projects = projects,
                        onBack = { navController.popBackStack() },
                        onSave = { vm.saveCalculation(it) }
                    )
                }

                composable("calc_floor") {
                    FloorCalcScreen(
                        settings = settings,
                        projects = projects,
                        onBack = { navController.popBackStack() },
                        onSave = { vm.saveCalculation(it) }
                    )
                }

                composable("calc_paint") {
                    PaintCalcScreen(
                        settings = settings,
                        projects = projects,
                        onBack = { navController.popBackStack() },
                        onSave = { vm.saveCalculation(it) }
                    )
                }

                composable("calc_mortar") {
                    MortarCalcScreen(
                        settings = settings,
                        projects = projects,
                        onBack = { navController.popBackStack() },
                        onSave = { vm.saveCalculation(it) }
                    )
                }

                composable("calc_blocks") {
                    BlockCalcScreen(
                        settings = settings,
                        projects = projects,
                        onBack = { navController.popBackStack() },
                        onSave = { vm.saveCalculation(it) }
                    )
                }

                composable("budgets") {
                    BudgetsScreen(
                        budgets = budgets,
                        allItems = budgetItems,
                        projects = projects,
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onOpenBudget = { id -> navController.navigate("budget_detail/$id") },
                        onCreateBudget = { b, cb -> vm.saveBudget(b, cb) },
                        onDuplicateBudget = { b -> vm.duplicateBudget(b) },
                        onDeleteBudget = vm::deleteBudget
                    )
                }

                composable(
                    route = "budget_detail/{budgetId}",
                    arguments = listOf(navArgument("budgetId") { type = NavType.LongType })
                ) { entry ->
                    val id = entry.arguments?.getLong("budgetId") ?: 0L
                    BudgetDetailScreen(
                        budget = budgets.firstOrNull { it.id == id },
                        items = budgetItems.filter { it.budgetId == id },
                        onBack = { navController.popBackStack() },
                        onSaveBudget = { vm.saveBudget(it) },
                        onDuplicateBudget = { b, cb -> vm.duplicateBudget(b, cb) },
                        onSaveItem = vm::saveBudgetItem,
                        onDeleteItem = vm::deleteBudgetItem,
                        onOpenBudget = { newId ->
                            navController.navigate("budget_detail/$newId") {
                                popUpTo("budgets") { inclusive = false }
                            }
                        }
                    )
                }

                composable("room_designer") {
                    RoomDesignerScreen(
                        designs = designs,
                        projects = projects,
                        onBack = { navController.popBackStack() },
                        onSaveDesign = { vm.saveRoomDesign(it) },
                        onDeleteDesign = vm::deleteRoomDesign
                    )
                }

                composable("planner") {
                    PlannerScreen(
                        projects = projects,
                        allTasks = tasks,
                        onBack = { navController.popBackStack() },
                        onToggleTask = vm::toggleTask,
                        onSaveTask = vm::saveTask,
                        onDeleteTask = vm::deleteTask,
                        onAddDefaultStages = vm::addDefaultStages,
                        onNavigateToProjects = { navController.navigate("projects") }
                    )
                }

                composable(
                    route = "planner/{projectId}",
                    arguments = listOf(navArgument("projectId") { type = NavType.LongType })
                ) { entry ->
                    val pid = entry.arguments?.getLong("projectId")
                    PlannerScreen(
                        projects = projects,
                        allTasks = tasks,
                        initialProjectId = pid,
                        onBack = { navController.popBackStack() },
                        onToggleTask = vm::toggleTask,
                        onSaveTask = vm::saveTask,
                        onDeleteTask = vm::deleteTask,
                        onAddDefaultStages = vm::addDefaultStages,
                        onNavigateToProjects = { navController.navigate("projects") }
                    )
                }

                composable("assistant") {
                    AssistantScreen(
                        settings = settings,
                        projects = projects,
                        calculations = calculations,
                        budgets = budgets,
                        budgetItems = budgetItems,
                        designs = designs,
                        tasks = tasks,
                        onNavigate = { navController.navigate(it) }
                    )
                }

                composable("projects") {
                    ProjectsScreen(
                        projects = projects,
                        calculations = calculations,
                        budgets = budgets,
                        designs = designs,
                        tasks = tasks,
                        settings = settings,
                        onOpenProject = { id -> navController.navigate("project_detail/$id") },
                        onSaveProject = { proj, addStages -> vm.saveProject(proj, addStages) },
                        onDeleteProject = vm::deleteProject,
                        onNavigate = { navController.navigate(it) }
                    )
                }

                composable(
                    route = "project_detail/{projectId}",
                    arguments = listOf(navArgument("projectId") { type = NavType.LongType })
                ) { entry ->
                    val pid = entry.arguments?.getLong("projectId") ?: 0L
                    ProjectDetailScreen(
                        project = projects.firstOrNull { it.id == pid },
                        calculations = calculations.filter { it.projectId == pid },
                        budgets = budgets.filter { it.projectId == pid },
                        allBudgetItems = budgetItems,
                        designs = designs.filter { it.projectId == pid },
                        tasks = tasks.filter { it.projectId == pid },
                        onBack = { navController.popBackStack() },
                        onUpdateProject = { vm.saveProject(it, false) },
                        onOpenBudget = { bid -> navController.navigate("budget_detail/$bid") },
                        onOpenPlanner = { id -> navController.navigate("planner/$id") },
                        onOpenDesigner = { navController.navigate("room_designer") },
                        onDeleteCalculation = vm::deleteCalculation
                    )
                }

                composable("knowledge") {
                    KnowledgeScreen(onBack = { navController.popBackStack() })
                }

                composable("settings") {
                    SettingsScreen(
                        settings = settings,
                        onUpdateSettings = vm::updateSettings,
                        onRestoreSampleData = { vm.restoreSampleData() },
                        onClearAllData = { vm.clearAllData() },
                        onOpenKnowledge = { navController.navigate("knowledge") }
                    )
                }
            }
        }
    }
}
