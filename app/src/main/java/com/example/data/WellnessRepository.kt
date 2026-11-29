package com.example.data

import android.content.Context
import com.example.model.MoodEntry
import com.example.model.UserProfile
import com.example.model.WorkoutEnvironment
import com.example.model.WorkoutLog
import com.example.model.WorkoutProgram
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WellnessRepository(context: Context) {
    private val dao = WellnessDatabase.getInstance(context).wellnessDao()
    private val localUserId = "local"

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        dao.observeProfile().map { entity ->
            entity?.let {
                UserProfile(
                    id = it.id,
                    userId = localUserId,
                    displayName = it.displayName,
                    weeklyWorkoutGoal = it.weeklyWorkoutGoal,
                    preferredEnvironment = it.preferredEnvironment
                )
            }
        }

    fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLog>> =
        dao.observeWorkoutLogs().map { rows ->
            rows.map { row ->
                WorkoutLog(
                    id = row.id.toString(),
                    userId = localUserId,
                    workoutId = row.workoutId,
                    workoutTitle = row.workoutTitle,
                    environment = row.environment,
                    durationMinutes = row.durationMinutes,
                    completedExercisesCount = row.completedExercisesCount,
                    totalSetsCompleted = row.totalSetsCompleted,
                    dateKey = row.dateKey,
                    monthKey = row.monthKey,
                    postWorkoutFeeling = row.postWorkoutFeeling
                )
            }
        }

    fun observeMoodEntries(userId: String): Flow<List<MoodEntry>> =
        dao.observeMoodEntries().map { rows ->
            rows.map { row ->
                MoodEntry(
                    id = row.dateKey,
                    userId = localUserId,
                    dateKey = row.dateKey,
                    monthKey = row.monthKey,
                    moodScore = row.moodScore,
                    moodLabel = row.moodLabel,
                    energyLevel = row.energyLevel,
                    sleepQuality = row.sleepQuality,
                    note = row.note,
                    trainedToday = row.trainedToday
                )
            }
        }

    suspend fun ensureProfileExists(userId: String): Result<Unit> = runCatching {
        if (dao.observeProfileOnce() == null) {
            dao.saveProfile(LocalUserProfileEntity())
        }
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        weeklyWorkoutGoal: Int,
        preferredEnvironment: WorkoutEnvironment
    ): Result<Unit> = runCatching {
        val cleanName = displayName.trim()
        require(cleanName.length in 1..40) { "O nome deve ter entre 1 e 40 caracteres." }
        require(weeklyWorkoutGoal in 1..7) { "A meta semanal deve ficar entre 1 e 7 treinos." }
        dao.saveProfile(
            LocalUserProfileEntity(
                displayName = cleanName,
                weeklyWorkoutGoal = weeklyWorkoutGoal.toLong(),
                preferredEnvironment = preferredEnvironment.wireValue
            )
        )
    }

    suspend fun logWorkout(
        userId: String,
        program: WorkoutProgram,
        durationMinutes: Int,
        completedExercisesCount: Int,
        totalSetsCompleted: Int,
        postWorkoutFeeling: Int
    ): Result<Unit> = runCatching {
        val now = Date()
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
        val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(now)
        dao.insertWorkout(
            LocalWorkoutLogEntity(
                workoutId = program.id,
                workoutTitle = program.title.take(100),
                environment = program.environment.wireValue,
                durationMinutes = durationMinutes.coerceIn(1, 300).toLong(),
                completedExercisesCount = completedExercisesCount.coerceIn(1, 50).toLong(),
                totalSetsCompleted = totalSetsCompleted.coerceIn(1, 200).toLong(),
                dateKey = dateKey,
                monthKey = monthKey,
                postWorkoutFeeling = postWorkoutFeeling.coerceIn(1, 5).toLong(),
                createdAt = now.time
            )
        )
    }

    suspend fun saveMoodEntry(
        userId: String,
        dateKey: String,
        moodScore: Int,
        moodLabel: String,
        energyLevel: Int,
        sleepQuality: Int,
        note: String,
        trainedToday: Boolean
    ): Result<Unit> = runCatching {
        require(dateKey.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) {
            "Formato de data invalido."
        }
        dao.saveMoodEntry(
            LocalMoodEntryEntity(
                dateKey = dateKey,
                monthKey = dateKey.substring(0, 7),
                moodScore = moodScore.coerceIn(1, 5).toLong(),
                moodLabel = moodLabel.trim().take(30).ifEmpty { "Tranquila" },
                energyLevel = energyLevel.coerceIn(1, 5).toLong(),
                sleepQuality = sleepQuality.coerceIn(1, 5).toLong(),
                note = note.trim().take(500).ifEmpty { null },
                trainedToday = trainedToday,
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
