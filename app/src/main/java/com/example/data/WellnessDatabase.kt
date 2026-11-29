package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profile")
data class LocalUserProfileEntity(
    @PrimaryKey val id: String = "local",
    val displayName: String = "Giovanna",
    val weeklyWorkoutGoal: Long = 4L,
    val preferredEnvironment: String = "gym"
)

@Entity(tableName = "workout_logs")
data class LocalWorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: String,
    val workoutTitle: String,
    val environment: String,
    val durationMinutes: Long,
    val completedExercisesCount: Long,
    val totalSetsCompleted: Long,
    val dateKey: String,
    val monthKey: String,
    val postWorkoutFeeling: Long,
    val createdAt: Long
)

@Entity(tableName = "mood_entries")
data class LocalMoodEntryEntity(
    @PrimaryKey val dateKey: String,
    val monthKey: String,
    val moodScore: Long,
    val moodLabel: String,
    val energyLevel: Long,
    val sleepQuality: Long,
    val note: String?,
    val trainedToday: Boolean,
    val updatedAt: Long
)

@Dao
interface WellnessDao {
    @Query("SELECT * FROM user_profile WHERE id = 'local' LIMIT 1")
    fun observeProfile(): Flow<LocalUserProfileEntity?>

    @Query("SELECT * FROM user_profile LIMIT 1")
    suspend fun observeProfileOnce(): LocalUserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: LocalUserProfileEntity)

    @Query("SELECT * FROM workout_logs ORDER BY dateKey DESC, id DESC")
    fun observeWorkoutLogs(): Flow<List<LocalWorkoutLogEntity>>

    @Insert
    suspend fun insertWorkout(log: LocalWorkoutLogEntity)

    @Query("SELECT * FROM mood_entries ORDER BY dateKey DESC")
    fun observeMoodEntries(): Flow<List<LocalMoodEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMoodEntry(entry: LocalMoodEntryEntity)
}

@Database(
    entities = [
        LocalUserProfileEntity::class,
        LocalWorkoutLogEntity::class,
        LocalMoodEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WellnessDatabase : RoomDatabase() {
    abstract fun wellnessDao(): WellnessDao

    companion object {
        @Volatile private var INSTANCE: WellnessDatabase? = null

        fun getInstance(context: Context): WellnessDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WellnessDatabase::class.java,
                    "giofit_local.db"
                ).build().also { INSTANCE = it }
            }
    }
}
