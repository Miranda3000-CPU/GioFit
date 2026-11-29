package com.example

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthScreen
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.WellnessRepository
import com.example.model.UiState
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoodAndScienceScreen
import com.example.ui.screens.MoodScienceSection
import com.example.ui.screens.ReportsAndProfileScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.GiovannaWellnessTheme
import com.example.ui.viewmodel.MainWellnessViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_WORKOUTS = "workouts"
const val ROUTE_MOOD_SCIENCE = "mood_science"
const val ROUTE_REPORTS = "reports"

private data class WellnessNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val wellnessDestinations = listOf(
    WellnessNavDestination(ROUTE_HOME, "Inicio", Icons.Rounded.Home, Icons.Outlined.Home),
    WellnessNavDestination(ROUTE_WORKOUTS, "Treinos", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    WellnessNavDestination(ROUTE_MOOD_SCIENCE, "Humor", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    WellnessNavDestination(ROUTE_REPORTS, "Relatorios", Icons.Rounded.BarChart, Icons.Outlined.BarChart)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GiovannaWellnessTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            WellnessAppShell(currentUserId = user.uid)
        }
    }
}

@Composable
fun WellnessAppShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MainWellnessViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainWellnessViewModel(WellnessRepository(db), currentUserId)
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val workoutLogsState by viewModel.workoutLogsState.collectAsStateWithLifecycle()
    val moodEntriesState by viewModel.moodEntriesState.collectAsStateWithLifecycle()
    val selectedEnvironment by viewModel.selectedEnvironment.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()
    val selectedMonthOffset by viewModel.selectedMonthOffset.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSavingAction.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    var initialMoodSection by remember { mutableStateOf(MoodScienceSection.MOOD) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.timerCompletedEvents.collect { exerciseName ->
            triggerTimerCompletedFeedback(context)
            snackbarHostState.showSnackbar("Descanso concluido: $exerciseName")
        }
    }

    val workoutLogs = (workoutLogsState as? UiState.Success)?.data.orEmpty()
    val moodEntries = (moodEntriesState as? UiState.Success)?.data.orEmpty()
    val todayDateKey = remember { viewModel.todayDateKey() }
    val workoutsThisWeek = remember(workoutLogs) {
        viewModel.countWorkoutsThisWeek(workoutLogs)
    }
    val monthlyReport = remember(selectedMonthOffset, workoutLogs, moodEntries) {
        viewModel.buildMonthlyReport(selectedMonthOffset, workoutLogs, moodEntries)
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        wellnessDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        wellnessDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            profileState = profileState,
                            workoutLogsState = workoutLogsState,
                            moodEntriesState = moodEntriesState,
                            todayDateKey = todayDateKey,
                            workoutsThisWeek = workoutsThisWeek,
                            onOpenWorkouts = { env ->
                                viewModel.selectEnvironment(env)
                                navigateToTab(ROUTE_WORKOUTS)
                            },
                            onStartRecommendedWorkout = { program ->
                                viewModel.selectEnvironment(program.environment)
                                viewModel.startWorkout(program)
                                navigateToTab(ROUTE_WORKOUTS)
                            },
                            onOpenMoodCheckIn = {
                                initialMoodSection = MoodScienceSection.MOOD
                                navigateToTab(ROUTE_MOOD_SCIENCE)
                            },
                            onOpenScience = {
                                initialMoodSection = MoodScienceSection.SCIENCE
                                navigateToTab(ROUTE_MOOD_SCIENCE)
                            },
                            onOpenEditName = {
                                showEditProfileDialog = true
                                navigateToTab(ROUTE_REPORTS)
                            }
                        )
                    }

                    composable(ROUTE_WORKOUTS) {
                        WorkoutsScreen(
                            selectedEnvironment = selectedEnvironment,
                            activeSession = activeSession,
                            restTimer = restTimer,
                            isSaving = isSaving,
                            onSelectEnvironment = viewModel::selectEnvironment,
                            onStartWorkout = viewModel::startWorkout,
                            onSelectExerciseIndex = viewModel::selectExerciseInSession,
                            onCompleteSet = { exerciseId -> viewModel.completeSet(exerciseId, true) },
                            onDecrementSet = viewModel::decrementSet,
                            onStartRestTimer = viewModel::startRestTimer,
                            onToggleRestPause = viewModel::toggleRestPause,
                            onAdjustRestSeconds = viewModel::adjustRestSeconds,
                            onSkipRest = viewModel::stopRestTimer,
                            onFinishWorkout = { feeling ->
                                viewModel.finishActiveWorkout(feeling) {
                                    navigateToTab(ROUTE_REPORTS)
                                }
                            },
                            onDiscardWorkout = viewModel::discardActiveWorkout
                        )
                    }

                    composable(ROUTE_MOOD_SCIENCE) {
                        MoodAndScienceScreen(
                            moodEntriesState = moodEntriesState,
                            todayDateKey = todayDateKey,
                            initialSection = initialMoodSection,
                            isSaving = isSaving,
                            onSaveMood = viewModel::saveMoodForToday
                        )
                    }

                    composable(ROUTE_REPORTS) {
                        ReportsAndProfileScreen(
                            report = monthlyReport,
                            monthOffset = selectedMonthOffset,
                            profileState = profileState,
                            showEditProfileDialog = showEditProfileDialog,
                            onDismissEditProfileDialog = { showEditProfileDialog = false },
                            onOpenEditProfileDialog = { showEditProfileDialog = true },
                            onShiftMonth = viewModel::shiftSelectedMonth,
                            onSaveProfile = viewModel::updateUserProfile,
                            onSignOut = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun triggerTimerCompletedFeedback(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(320L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(320L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(320L)
            }
        }
    } catch (_: Exception) {
        // Ignore if device has no vibrator
    }

    try {
        val notificationUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
        val ringtone = android.media.RingtoneManager.getRingtone(context, notificationUri)
        ringtone?.play()
    } catch (_: Exception) {
        // Ignore if notification audio is unavailable
    }
}
