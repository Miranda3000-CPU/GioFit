package com.example.data

import android.content.Context
import com.example.R
import com.example.model.MoodEntry
import com.example.model.UserProfile
import com.example.model.WorkoutEnvironment
import com.example.model.WorkoutLog
import com.example.model.WorkoutProgram
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WellnessRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Usuaria precisa entrar com Google antes de acessar os dados.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessao divergente ao observar perfil." }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessao divergente ao observar treinos." }
        val path = "users/$userId/workoutLogs"
        emitAll(
            db.collection("users").document(userId).collection("workoutLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WorkoutLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMoodEntries(userId: String): Flow<List<MoodEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessao divergente ao observar humor." }
        val path = "users/$userId/moodEntries"
        emitAll(
            db.collection("users").document(userId).collection("moodEntries")
                .orderBy("dateKey", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MoodEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(userId: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessao divergente ao criar perfil." }
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to "Giovanna",
                    "weeklyWorkoutGoal" to 4L,
                    "preferredEnvironment" to WorkoutEnvironment.GYM.wireValue,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        weeklyWorkoutGoal: Int,
        preferredEnvironment: WorkoutEnvironment
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessao divergente ao atualizar perfil." }
            val cleanName = displayName.trim()
            require(cleanName.length in 1..40) { "O nome deve ter entre 1 e 40 caracteres." }
            require(weeklyWorkoutGoal in 1..7) { "A meta semanal deve ficar entre 1 e 7 treinos." }

            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "weeklyWorkoutGoal" to weeklyWorkoutGoal.toLong(),
                        "preferredEnvironment" to preferredEnvironment.wireValue,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "weeklyWorkoutGoal" to weeklyWorkoutGoal.toLong(),
                        "preferredEnvironment" to preferredEnvironment.wireValue,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logWorkout(
        userId: String,
        program: WorkoutProgram,
        durationMinutes: Int,
        completedExercisesCount: Int,
        totalSetsCompleted: Int,
        postWorkoutFeeling: Int
    ): Result<Unit> {
        var docPath = "users/$userId/workoutLogs"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessao divergente ao registrar treino." }

            val now = Date()
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
            val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(now)
            val safeDuration = durationMinutes.coerceIn(1, 300)
            val safeExercises = completedExercisesCount.coerceIn(1, 50)
            val safeSets = totalSetsCompleted.coerceIn(1, 200)
            val safeFeeling = postWorkoutFeeling.coerceIn(1, 5)

            val docRef = db.collection("users").document(uid)
                .collection("workoutLogs").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "workoutId" to program.id,
                "workoutTitle" to program.title.take(100),
                "environment" to program.environment.wireValue,
                "durationMinutes" to safeDuration.toLong(),
                "completedExercisesCount" to safeExercises.toLong(),
                "totalSetsCompleted" to safeSets.toLong(),
                "dateKey" to dateKey,
                "monthKey" to monthKey,
                "postWorkoutFeeling" to safeFeeling.toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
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
    ): Result<Unit> {
        val docPath = "users/$userId/moodEntries/$dateKey"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sessao divergente ao registrar humor." }
            require(dateKey.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) {
                "Formato de data invalido."
            }
            val monthKey = dateKey.substring(0, 7)
            val cleanLabel = moodLabel.trim().take(30).ifEmpty { "Tranquila" }
            val cleanNote = note.trim().take(500)

            val docRef = db.collection("users").document(uid)
                .collection("moodEntries").document(dateKey)
            val existingSnapshot = docRef.get().await()

            if (existingSnapshot.exists()) {
                val updatePayload = mapOf(
                    "moodScore" to moodScore.coerceIn(1, 5).toLong(),
                    "moodLabel" to cleanLabel,
                    "energyLevel" to energyLevel.coerceIn(1, 5).toLong(),
                    "sleepQuality" to sleepQuality.coerceIn(1, 5).toLong(),
                    "note" to cleanNote,
                    "trainedToday" to trainedToday,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "monthKey" to monthKey,
                    "moodScore" to moodScore.coerceIn(1, 5).toLong(),
                    "moodLabel" to cleanLabel,
                    "energyLevel" to energyLevel.coerceIn(1, 5).toLong(),
                    "sleepQuality" to sleepQuality.coerceIn(1, 5).toLong(),
                    "trainedToday" to trainedToday,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanNote.isNotEmpty()) {
                    createPayload["note"] = cleanNote
                }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
