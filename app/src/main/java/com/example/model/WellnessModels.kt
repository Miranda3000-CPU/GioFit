package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class WorkoutEnvironment(val wireValue: String, val labelPt: String) {
    GYM("gym", "Academia"),
    HOME("home", "Em Casa");

    companion object {
        fun fromWire(raw: String?): WorkoutEnvironment =
            entries.firstOrNull { it.wireValue == raw } ?: GYM
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Giovanna",
    val weeklyWorkoutGoal: Long = 4L,
    val preferredEnvironment: String = WorkoutEnvironment.GYM.wireValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workoutId: String = "",
    val workoutTitle: String = "",
    val environment: String = WorkoutEnvironment.GYM.wireValue,
    val durationMinutes: Long = 30L,
    val completedExercisesCount: Long = 1L,
    val totalSetsCompleted: Long = 1L,
    val dateKey: String = "",
    val monthKey: String = "",
    val postWorkoutFeeling: Long = 5L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MoodEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val monthKey: String = "",
    val moodScore: Long = 4L,
    val moodLabel: String = "Tranquila",
    val energyLevel: Long = 3L,
    val sleepQuality: Long = 4L,
    val note: String? = null,
    val trainedToday: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class ExerciseAnimationType {
    SQUAT,
    HIP_THRUST,
    LUNGE,
    ROMANIAN_DEADLIFT,
    GLUTE_KICKBACK,
    ROW,
    SHOULDER_PRESS,
    PUSH_UP,
    PLANK,
    CAT_COW
}

data class ExerciseTemplate(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val sets: Int,
    val repsDescription: String,
    val restSeconds: Int,
    val animationType: ExerciseAnimationType,
    val inhaleCue: String,
    val exhaleCue: String,
    val postureCues: List<String>,
    val safetyTip: String
)

data class WorkoutProgram(
    val id: String,
    val title: String,
    val subtitle: String,
    val environment: WorkoutEnvironment,
    val estimatedMinutes: Int,
    val focusTag: String,
    val level: String,
    val exercises: List<ExerciseTemplate>
)

data class ScientificArticle(
    val id: String,
    val title: String,
    val authorsAndJournal: String,
    val year: Int,
    val category: String,
    val summary: String,
    val keyFinding: String,
    val practicalTip: String,
    val referenceCitation: String
)

data class MoodOption(
    val score: Int,
    val label: String,
    val description: String
)
