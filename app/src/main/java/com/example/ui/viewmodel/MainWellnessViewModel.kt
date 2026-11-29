package com.example.ui.viewmodel

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WellnessCatalog
import com.example.data.WellnessRepository
import com.example.model.MoodEntry
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WorkoutEnvironment
import com.example.model.WorkoutLog
import com.example.model.WorkoutProgram
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class RestTimerState(
    val isActive: Boolean = false,
    val isRunning: Boolean = false,
    val exerciseName: String = "",
    val totalSeconds: Int = 60,
    val remainingSeconds: Int = 0
)

data class ActiveWorkoutSession(
    val program: WorkoutProgram,
    val startedAtElapsedMs: Long,
    val completedSetsByExercise: Map<String, Int> = emptyMap(),
    val selectedExerciseIndex: Int = 0
)

data class MonthlyChartPoint(
    val dayOfMonth: Int,
    val dateKey: String,
    val moodScore: Float,
    val energyScore: Float,
    val trained: Boolean
)

data class MonthlyReportSummary(
    val monthKey: String,
    val monthLabel: String,
    val totalWorkouts: Int,
    val gymWorkouts: Int,
    val homeWorkouts: Int,
    val totalMinutes: Int,
    val totalSets: Int,
    val averageMood: Float?,
    val averageMoodOnWorkoutDays: Float?,
    val averageMoodOnRestDays: Float?,
    val weeklyWorkoutCounts: List<Int>,
    val moodPoints: List<MonthlyChartPoint>,
    val moodEntriesInMonth: List<MoodEntry>
)

class MainWellnessViewModel(
    private val repository: WellnessRepository,
    private val currentUserId: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            UiState.Success(profile ?: UserProfile(userId = currentUserId, displayName = "Giovanna"))
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Erro ao carregar perfil."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val workoutLogsState: StateFlow<UiState<List<WorkoutLog>>> = repository.observeWorkoutLogs(currentUserId)
        .map<List<WorkoutLog>, UiState<List<WorkoutLog>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing workoutLogs", rootError)
            emit(UiState.Error(rootError.message ?: "Erro ao carregar historico de treinos."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val moodEntriesState: StateFlow<UiState<List<MoodEntry>>> = repository.observeMoodEntries(currentUserId)
        .map<List<MoodEntry>, UiState<List<MoodEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing moodEntries", rootError)
            emit(UiState.Error(rootError.message ?: "Erro ao carregar diario de humor."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _selectedEnvironment = MutableStateFlow(WorkoutEnvironment.GYM)
    val selectedEnvironment: StateFlow<WorkoutEnvironment> = _selectedEnvironment.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveWorkoutSession?>(null)
    val activeSession: StateFlow<ActiveWorkoutSession?> = _activeSession.asStateFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private val _selectedMonthOffset = MutableStateFlow(0)
    val selectedMonthOffset: StateFlow<Int> = _selectedMonthOffset.asStateFlow()

    private val _isSavingAction = MutableStateFlow(false)
    val isSavingAction: StateFlow<Boolean> = _isSavingAction.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _timerCompletedEvents = MutableSharedFlow<String>(extraBufferCapacity = 2)
    val timerCompletedEvents: SharedFlow<String> = _timerCompletedEvents.asSharedFlow()

    private var timerJob: Job? = null
    private var hasSyncedInitialEnv = false

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId)
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (!hasSyncedInitialEnv && state is UiState.Success) {
                    _selectedEnvironment.value = WorkoutEnvironment.fromWire(state.data.preferredEnvironment)
                    hasSyncedInitialEnv = true
                }
            }
        }
    }

    fun selectEnvironment(environment: WorkoutEnvironment) {
        _selectedEnvironment.value = environment
    }

    fun shiftSelectedMonth(delta: Int) {
        _selectedMonthOffset.update { current -> (current + delta).coerceIn(-12, 0) }
    }

    fun startWorkout(program: WorkoutProgram) {
        val current = _activeSession.value
        if (current?.program?.id == program.id) return
        stopRestTimer()
        _activeSession.value = ActiveWorkoutSession(
            program = program,
            startedAtElapsedMs = SystemClock.elapsedRealtime()
        )
    }

    fun selectExerciseInSession(index: Int) {
        _activeSession.update { session ->
            session?.copy(selectedExerciseIndex = index.coerceIn(0, (session.program.exercises.size - 1).coerceAtLeast(0)))
        }
    }

    fun completeSet(exerciseId: String, autoStartRest: Boolean = true) {
        val session = _activeSession.value ?: return
        val exercise = session.program.exercises.firstOrNull { it.id == exerciseId } ?: return
        val currentDone = session.completedSetsByExercise[exerciseId] ?: 0
        val nextDone = (currentDone + 1).coerceAtMost(exercise.sets)
        val updatedMap = session.completedSetsByExercise.toMutableMap().apply {
            put(exerciseId, nextDone)
        }
        _activeSession.value = session.copy(completedSetsByExercise = updatedMap)

        if (autoStartRest) {
            startRestTimer(exercise.name, exercise.restSeconds)
        }
    }

    fun decrementSet(exerciseId: String) {
        val session = _activeSession.value ?: return
        val currentDone = session.completedSetsByExercise[exerciseId] ?: 0
        val nextDone = (currentDone - 1).coerceAtLeast(0)
        val updatedMap = session.completedSetsByExercise.toMutableMap().apply {
            put(exerciseId, nextDone)
        }
        _activeSession.value = session.copy(completedSetsByExercise = updatedMap)
    }

    fun startRestTimer(exerciseName: String, durationSeconds: Int) {
        val safeSeconds = durationSeconds.coerceIn(10, 300)
        timerJob?.cancel()
        _restTimer.value = RestTimerState(
            isActive = true,
            isRunning = true,
            exerciseName = exerciseName,
            totalSeconds = safeSeconds,
            remainingSeconds = safeSeconds
        )
        launchCountdownLoop()
    }

    fun toggleRestPause() {
        val current = _restTimer.value
        if (!current.isActive || current.remainingSeconds <= 0) return
        if (current.isRunning) {
            timerJob?.cancel()
            _restTimer.value = current.copy(isRunning = false)
        } else {
            _restTimer.value = current.copy(isRunning = true)
            launchCountdownLoop()
        }
    }

    fun adjustRestSeconds(deltaSeconds: Int) {
        val current = _restTimer.value
        if (!current.isActive) return
        val updatedRemaining = (current.remainingSeconds + deltaSeconds).coerceIn(0, 300)
        val updatedTotal = maxOf(current.totalSeconds, updatedRemaining)
        if (updatedRemaining == 0) {
            completeRestTimer()
            return
        }
        val wasRunning = current.isRunning
        timerJob?.cancel()
        _restTimer.value = current.copy(
            totalSeconds = updatedTotal,
            remainingSeconds = updatedRemaining
        )
        if (wasRunning) {
            launchCountdownLoop()
        }
    }

    fun stopRestTimer() {
        timerJob?.cancel()
        _restTimer.value = RestTimerState()
    }

    private fun launchCountdownLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var lastTickMs = SystemClock.elapsedRealtime()
            while (isActive) {
                delay(250L)
                val nowMs = SystemClock.elapsedRealtime()
                if (nowMs - lastTickMs >= 1000L) {
                    val steps = ((nowMs - lastTickMs) / 1000L).toInt()
                    lastTickMs += steps * 1000L
                    val current = _restTimer.value
                    if (!current.isRunning) break
                    val nextRemaining = (current.remainingSeconds - steps).coerceAtLeast(0)
                    if (nextRemaining == 0) {
                        completeRestTimer()
                        break
                    } else {
                        _restTimer.value = current.copy(remainingSeconds = nextRemaining)
                    }
                }
            }
        }
    }

    private fun completeRestTimer() {
        timerJob?.cancel()
        val exerciseName = _restTimer.value.exerciseName
        _restTimer.value = _restTimer.value.copy(isRunning = false, remainingSeconds = 0)
        _timerCompletedEvents.tryEmit(exerciseName)
    }

    fun discardActiveWorkout() {
        stopRestTimer()
        _activeSession.value = null
    }

    fun finishActiveWorkout(postWorkoutFeeling: Int, onCompleted: () -> Unit) {
        val session = _activeSession.value ?: return
        viewModelScope.launch {
            _isSavingAction.value = true
            val elapsedMinutes = (((SystemClock.elapsedRealtime() - session.startedAtElapsedMs) / 60000L).toInt())
                .coerceAtLeast(1)
                .let { actual ->
                    if (actual < 3) session.program.estimatedMinutes else actual
                }
            val totalSets = session.completedSetsByExercise.values.sum().coerceAtLeast(1)
            val completedExercises = session.completedSetsByExercise.count { it.value > 0 }.coerceAtLeast(1)

            val result = repository.logWorkout(
                userId = currentUserId,
                program = session.program,
                durationMinutes = elapsedMinutes,
                completedExercisesCount = completedExercises,
                totalSetsCompleted = totalSets,
                postWorkoutFeeling = postWorkoutFeeling
            )
            _isSavingAction.value = false
            result.onSuccess {
                stopRestTimer()
                _activeSession.value = null
                _snackbarEvents.emit("Treino salvo com sucesso!")
                onCompleted()
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: "Nao foi possivel salvar o treino.")
            }
        }
    }

    fun saveMoodForToday(
        moodScore: Int,
        energyLevel: Int,
        sleepQuality: Int,
        note: String,
        trainedToday: Boolean
    ) {
        val option = WellnessCatalog.moodOptions.firstOrNull { it.score == moodScore }
            ?: WellnessCatalog.moodOptions[3]
        val todayKey = todayDateKey()
        viewModelScope.launch {
            _isSavingAction.value = true
            val result = repository.saveMoodEntry(
                userId = currentUserId,
                dateKey = todayKey,
                moodScore = moodScore,
                moodLabel = option.label,
                energyLevel = energyLevel,
                sleepQuality = sleepQuality,
                note = note,
                trainedToday = trainedToday
            )
            _isSavingAction.value = false
            result.onSuccess {
                _snackbarEvents.emit("Humor de hoje registrado!")
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: "Erro ao salvar registro de humor.")
            }
        }
    }

    fun updateUserProfile(
        displayName: String,
        weeklyWorkoutGoal: Int,
        preferredEnvironment: WorkoutEnvironment
    ) {
        viewModelScope.launch {
            _isSavingAction.value = true
            val result = repository.updateProfile(
                userId = currentUserId,
                displayName = displayName,
                weeklyWorkoutGoal = weeklyWorkoutGoal,
                preferredEnvironment = preferredEnvironment
            )
            _isSavingAction.value = false
            result.onSuccess {
                _selectedEnvironment.value = preferredEnvironment
                _snackbarEvents.emit("Perfil atualizado!")
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: "Erro ao atualizar perfil.")
            }
        }
    }

    fun buildMonthlyReport(
        monthOffset: Int,
        workoutLogs: List<WorkoutLog>,
        moodEntries: List<MoodEntry>
    ): MonthlyReportSummary {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, monthOffset)

        val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
        val rawMonthLabel = SimpleDateFormat("MMMM yyyy", Locale("pt", "BR")).format(cal.time)
        val monthLabel = rawMonthLabel.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale("pt", "BR")) else it.toString()
        }

        val monthWorkouts = workoutLogs.filter { it.monthKey == monthKey }
        val monthMoods = moodEntries.filter { it.monthKey == monthKey }
            .sortedBy { it.dateKey }

        val gymCount = monthWorkouts.count { it.environment == WorkoutEnvironment.GYM.wireValue }
        val homeCount = monthWorkouts.count { it.environment == WorkoutEnvironment.HOME.wireValue }
        val totalMinutes = monthWorkouts.sumOf { it.durationMinutes.toInt() }
        val totalSets = monthWorkouts.sumOf { it.totalSetsCompleted.toInt() }

        val weekCounts = MutableList(5) { 0 }
        monthWorkouts.forEach { log ->
            val day = log.dateKey.takeLast(2).toIntOrNull() ?: 1
            val bucket = ((day - 1) / 7).coerceIn(0, 4)
            weekCounts[bucket] = weekCounts[bucket] + 1
        }

        val workoutDatesInMonth = monthWorkouts.map { it.dateKey }.toSet()
        val chartPoints = monthMoods.map { entry ->
            val day = entry.dateKey.takeLast(2).toIntOrNull() ?: 1
            val trained = entry.trainedToday || workoutDatesInMonth.contains(entry.dateKey)
            MonthlyChartPoint(
                dayOfMonth = day,
                dateKey = entry.dateKey,
                moodScore = entry.moodScore.toFloat(),
                energyScore = entry.energyLevel.toFloat(),
                trained = trained
            )
        }

        val avgMood = if (monthMoods.isNotEmpty()) {
            monthMoods.map { it.moodScore.toFloat() }.average().toFloat()
        } else null

        val trainedMoods = monthMoods.filter { it.trainedToday || workoutDatesInMonth.contains(it.dateKey) }
        val restMoods = monthMoods.filter { !(it.trainedToday || workoutDatesInMonth.contains(it.dateKey)) }

        val avgTrainedMood = if (trainedMoods.isNotEmpty()) {
            trainedMoods.map { it.moodScore.toFloat() }.average().toFloat()
        } else null
        val avgRestMood = if (restMoods.isNotEmpty()) {
            restMoods.map { it.moodScore.toFloat() }.average().toFloat()
        } else null

        return MonthlyReportSummary(
            monthKey = monthKey,
            monthLabel = monthLabel,
            totalWorkouts = monthWorkouts.size,
            gymWorkouts = gymCount,
            homeWorkouts = homeCount,
            totalMinutes = totalMinutes,
            totalSets = totalSets,
            averageMood = avgMood,
            averageMoodOnWorkoutDays = avgTrainedMood,
            averageMoodOnRestDays = avgRestMood,
            weeklyWorkoutCounts = weekCounts,
            moodPoints = chartPoints,
            moodEntriesInMonth = monthMoods.sortedByDescending { it.dateKey }
        )
    }

    fun countWorkoutsThisWeek(workoutLogs: List<WorkoutLog>): Int {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val mondayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        return workoutLogs.count { it.dateKey >= mondayKey }
    }

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "MainWellnessVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
