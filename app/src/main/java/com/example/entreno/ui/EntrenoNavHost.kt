package com.example.entreno.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.entreno.data.WorkoutRepository
import com.example.entreno.ui.account.AccountViewModel
import com.example.entreno.ui.account.LoginScreen
import com.example.entreno.ui.account.ProfileScreen
import com.example.entreno.ui.account.RegisterScreen
import com.example.entreno.ui.account.SettingsViewModel
import com.example.entreno.ui.progress.HistoryScreen
import com.example.entreno.ui.progress.ProgressScreen
import com.example.entreno.ui.progress.ProgressState
import com.example.entreno.ui.progress.ProgressViewModel
import com.example.entreno.ui.routines.RoutineDetailScreen
import com.example.entreno.ui.routines.RoutineEditorScreen
import com.example.entreno.ui.routines.RoutineUiState
import com.example.entreno.ui.routines.RoutineViewModel
import com.example.entreno.ui.routines.RoutinesScreen
import com.example.entreno.ui.training.WorkoutScreen
import com.example.entreno.ui.training.WorkoutViewModel

private const val ROUTINE_ID = "routineId"
private const val NEW_ROUTINE_ID = -1

private enum class MainTab(val route: String, val label: String) {
    Routines("routines", "Rutinas"),
    History("history", "Historial"),
    Progress("progress", "Progreso"),
    Profile("profile", "Perfil"),
}

@Composable
fun EntrenoNavHost(
    routineViewModel: RoutineViewModel,
    accountViewModel: AccountViewModel,
    settingsViewModel: SettingsViewModel,
    workoutRepository: WorkoutRepository,
) {
    val accountState by accountViewModel.uiState.collectAsStateWithLifecycle()
    val userId = accountState.currentUser?.id
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route
    val selectedTab = MainTab.entries.indexOfFirst { it.route == currentRoute }
    val state by routineViewModel.uiState.collectAsStateWithLifecycle()
    val routines = (state as? RoutineUiState.Ready)?.routines.orEmpty()
    val onBack: () -> Unit = { navController.popBackStack() }

    fun openRoutines() {
        navController.navigate(MainTab.Routines.route) {
            popUpTo("login") { inclusive = true }
        }
    }

    LaunchedEffect(userId, currentRoute) {
        if (userId != null && (currentRoute == "login" || currentRoute == "register")) {
            openRoutines()
        }
    }

    Scaffold(
        bottomBar = {
            if (selectedTab >= 0) {
                MainTabs(selectedTab) { navController.selectTab(it) }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
        ) {
            composable("login") {
                LoginScreen(
                    state = accountState,
                    onLogin = accountViewModel::login,
                    onRegister = {
                        accountViewModel.clearError()
                        navController.navigate("register")
                    },
                    onOpenDemo = ::openRoutines,
                )
            }
            composable("register") {
                RegisterScreen(
                    state = accountState,
                    onRegister = accountViewModel::register,
                    onBack = {
                        accountViewModel.clearError()
                        navController.popBackStack()
                    },
                )
            }
            composable(MainTab.Routines.route) {
                RoutinesScreen(
                    state = state,
                    onCreate = { navController.navigate("editor") },
                    onRoutine = { id -> navController.navigate("routine/$id") },
                )
            }
            composable(
                route = "routine/{$ROUTINE_ID}",
                arguments = listOf(navArgument(ROUTINE_ID) { type = NavType.IntType }),
            ) { entry ->
                val routineId = requireNotNull(entry.arguments).getInt(ROUTINE_ID)
                RoutineDetailScreen(
                    state = state,
                    id = routineId,
                    onBack = onBack,
                    onEdit = { navController.navigate("editor?$ROUTINE_ID=$routineId") },
                    onDelete = routineViewModel::deleteRoutine,
                    onTrain = { navController.navigate("workout/$routineId") },
                )
            }
            composable(
                route = "editor?$ROUTINE_ID={$ROUTINE_ID}",
                arguments = listOf(navArgument(ROUTINE_ID) {
                    type = NavType.IntType
                    defaultValue = NEW_ROUTINE_ID
                }),
            ) { entry ->
                val routineId = requireNotNull(entry.arguments).getInt(ROUTINE_ID)
                RoutineEditorScreen(
                    routineId = routineId.takeUnless { it == NEW_ROUTINE_ID },
                    routine = routines.find { it.id == routineId },
                    onSave = routineViewModel::saveRoutine,
                    onBack = onBack,
                )
            }
            composable(
                route = "workout/{$ROUTINE_ID}",
                arguments = listOf(navArgument(ROUTINE_ID) { type = NavType.IntType }),
            ) { entry ->
                val routineId = requireNotNull(entry.arguments).getInt(ROUTINE_ID)
                val workout = viewModel(key = "workout-$userId") {
                    WorkoutViewModel(workoutRepository, userId)
                }
                WorkoutScreen(routines.find { it.id == routineId }, settings.weightUnit, workout, onBack) {
                    navController.navigate(MainTab.Progress.route) {
                        popUpTo(MainTab.Routines.route)
                    }
                }
            }
            composable(MainTab.History.route) {
                HistoryScreen(workoutState(workoutRepository, userId), settings.weightUnit, userId == null)
            }
            composable(MainTab.Progress.route) {
                ProgressScreen(workoutState(workoutRepository, userId), settings.weightUnit, userId == null)
            }
            composable(MainTab.Profile.route) {
                ProfileScreen(
                    state = accountState,
                    settings = settings,
                    onSaveName = accountViewModel::updateName,
                    onPhotoTaken = accountViewModel::updatePhoto,
                    onThemeMode = settingsViewModel::setThemeMode,
                    onWeightUnit = settingsViewModel::setWeightUnit,
                    onReminderChange = settingsViewModel::setReminder,
                    onLogout = {
                        accountViewModel.logout()
                        navController.navigate("login") {
                            popUpTo(MainTab.Routines.route) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun MainTabs(selectedIndex: Int, onSelect: (MainTab) -> Unit) {
    PrimaryTabRow(
        selectedTabIndex = selectedIndex,
        modifier = Modifier.navigationBarsPadding(),
    ) {
        MainTab.entries.forEachIndexed { index, tab ->
            Tab(
                selected = selectedIndex == index,
                text = { Text(tab.label) },
                onClick = { if (index != selectedIndex) onSelect(tab) },
            )
        }
    }
}

private fun NavHostController.selectTab(tab: MainTab) {
    // Rutinas ya está en la base de la pila. Restaurar aquí podría reabrir otra pestaña.
    if (tab == MainTab.Routines) {
        popBackStack(tab.route, inclusive = false, saveState = true)
        return
    }
    navigate(tab.route) {
        popUpTo(MainTab.Routines.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun workoutState(repository: WorkoutRepository, userId: Int?): ProgressState {
    val progress = viewModel(key = "progress-$userId") { ProgressViewModel(repository, userId) }
    val state by progress.state.collectAsStateWithLifecycle()
    return state
}
