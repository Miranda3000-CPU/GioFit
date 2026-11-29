package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.WellnessCatalog
import com.example.model.WorkoutEnvironment
import com.example.model.WorkoutProgram
import com.example.ui.components.ExerciseGifAnimation
import com.example.ui.components.ExerciseSpriteCatalogPreview
import com.example.ui.components.RestQuickStartChip
import com.example.ui.components.RestTimerCard
import com.example.ui.viewmodel.ActiveWorkoutSession
import com.example.ui.viewmodel.RestTimerState

@Composable
fun WorkoutsScreen(
    selectedEnvironment: WorkoutEnvironment,
    activeSession: ActiveWorkoutSession?,
    restTimer: RestTimerState,
    isSaving: Boolean,
    onSelectEnvironment: (WorkoutEnvironment) -> Unit,
    onStartWorkout: (WorkoutProgram) -> Unit,
    onSelectExerciseIndex: (Int) -> Unit,
    onCompleteSet: (String) -> Unit,
    onDecrementSet: (String) -> Unit,
    onStartRestTimer: (String, Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onAdjustRestSeconds: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onFinishWorkout: (Int) -> Unit,
    onDiscardWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeSession != null) {
        GuidedWorkoutPlayer(
            session = activeSession,
            restTimer = restTimer,
            isSaving = isSaving,
            onSelectExerciseIndex = onSelectExerciseIndex,
            onCompleteSet = onCompleteSet,
            onDecrementSet = onDecrementSet,
            onStartRestTimer = onStartRestTimer,
            onToggleRestPause = onToggleRestPause,
            onAdjustRestSeconds = onAdjustRestSeconds,
            onSkipRest = onSkipRest,
            onFinishWorkout = onFinishWorkout,
            onBackToCatalog = onDiscardWorkout,
            modifier = modifier
        )
    } else {
        WorkoutCatalogList(
            selectedEnvironment = selectedEnvironment,
            onSelectEnvironment = onSelectEnvironment,
            onStartWorkout = onStartWorkout,
            modifier = modifier
        )
    }
}

@Composable
private fun WorkoutCatalogList(
    selectedEnvironment: WorkoutEnvironment,
    onSelectEnvironment: (WorkoutEnvironment) -> Unit,
    onStartWorkout: (WorkoutProgram) -> Unit,
    modifier: Modifier = Modifier
) {
    val programs = remember(selectedEnvironment) {
        WellnessCatalog.workoutPrograms.filter { it.environment == selectedEnvironment }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Fichas de Treino",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Escolha entre academia ou casa. Cada exercicio inclui animacao demonstrativa, postura e cronometro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                ExerciseSpriteCatalogPreview()
            }

            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    WorkoutEnvironment.entries.forEachIndexed { index, env ->
                        SegmentedButton(
                            selected = selectedEnvironment == env,
                            onClick = { onSelectEnvironment(env) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                            icon = {
                                Icon(
                                    imageVector = if (env == WorkoutEnvironment.GYM) {
                                        Icons.Rounded.FitnessCenter
                                    } else {
                                        Icons.Rounded.Home
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("env_filter_${env.wireValue}")
                        ) {
                            Text(env.labelPt)
                        }
                    }
                }
            }

            items(programs, key = { it.id }) { program ->
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onStartWorkout(program) }
                        .testTag("workout_card_${program.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = program.focusTag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${program.estimatedMinutes} min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = program.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = program.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Preview first 3 exercise names
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            program.exercises.forEach { ex ->
                                Text(
                                    text = "• ${ex.name} (${ex.sets}x ${ex.repsDescription})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { onStartWorkout(program) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_workout_${program.id}")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Abrir ficha com animacoes")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidedWorkoutPlayer(
    session: ActiveWorkoutSession,
    restTimer: RestTimerState,
    isSaving: Boolean,
    onSelectExerciseIndex: (Int) -> Unit,
    onCompleteSet: (String) -> Unit,
    onDecrementSet: (String) -> Unit,
    onStartRestTimer: (String, Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onAdjustRestSeconds: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onFinishWorkout: (Int) -> Unit,
    onBackToCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var postWorkoutFeeling by remember { mutableIntStateOf(5) }

    BackHandler {
        showDiscardConfirm = true
    }

    val exercises = session.program.exercises
    val currentExercise = exercises.getOrElse(session.selectedExerciseIndex) { exercises.first() }
    val doneSets = session.completedSetsByExercise[currentExercise.id] ?: 0
    val totalSetsAll = exercises.sumOf { it.sets }
    val doneSetsAll = session.completedSetsByExercise.values.sum()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Guided Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { showDiscardConfirm = true },
                        modifier = Modifier.testTag("workout_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar as fichas"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.program.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$doneSetsAll de $totalSetsAll series concluidas • ${session.program.environment.labelPt}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Exercise selector chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(exercises, key = { _, ex -> ex.id }) { index, ex ->
                        val exDone = (session.completedSetsByExercise[ex.id] ?: 0) >= ex.sets
                        val isSelected = index == session.selectedExerciseIndex
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectExerciseIndex(index) },
                            label = {
                                Text("${index + 1}. ${ex.name.substringBefore(" com").take(18)}")
                            },
                            leadingIcon = if (exDone) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("exercise_chip_${ex.id}")
                        )
                    }
                }
            }

            // Active Rest Timer Card (when running or completed)
            if (restTimer.isActive) {
                item {
                    RestTimerCard(
                        timerState = restTimer,
                        onTogglePause = onToggleRestPause,
                        onAdjustSeconds = onAdjustRestSeconds,
                        onSkip = onSkipRest
                    )
                }
            }

            // Animated Exercise Demonstration ("GIF" Loop + Breathing Cue)
            item {
                ExerciseGifAnimation(
                    animationType = currentExercise.animationType,
                    inhaleCue = currentExercise.inhaleCue,
                    exhaleCue = currentExercise.exhaleCue
                )
            }

            // Exercise Title, Sets, and Rest Trigger
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentExercise.muscleGroup,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = currentExercise.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = "${currentExercise.sets}x ${currentExercise.repsDescription}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Set pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (setNum in 1..currentExercise.sets) {
                                val completed = setNum <= doneSets
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (completed) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (completed) onDecrementSet(currentExercise.id)
                                            else onCompleteSet(currentExercise.id)
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (completed) "S$setNum ✓" else "S$setNum",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (completed) {
                                                MaterialTheme.colorScheme.onSecondary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onCompleteSet(currentExercise.id) },
                                enabled = doneSets < currentExercise.sets,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("complete_set_button")
                            ) {
                                Text(
                                    if (doneSets < currentExercise.sets) {
                                        "Concluir serie ${doneSets + 1}"
                                    } else {
                                        "Todas as series feitas"
                                    }
                                )
                            }

                            RestQuickStartChip(
                                restSeconds = currentExercise.restSeconds,
                                onStartRest = {
                                    onStartRestTimer(currentExercise.name, currentExercise.restSeconds)
                                }
                            )
                        }
                    }
                }
            }

            // Posture & Safe Execution Cues
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HealthAndSafety,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "Execucao Segura & Postura",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        currentExercise.postureCues.forEach { cue ->
                            Text(
                                text = "• $cue",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Dica de seguranca: ${currentExercise.safetyTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Finish Workout CTA
            item {
                Button(
                    onClick = { showFinishDialog = true },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("finish_workout_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Finalizar e salvar treino")
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            title = { Text("Sair do treino atual?") },
            text = { Text("Seu progresso desta sessao ainda nao foi salvo no relatorio mensal.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardConfirm = false
                        onBackToCatalog()
                    }
                ) {
                    Text("Sair sem salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) {
                    Text("Continuar treino")
                }
            }
        )
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Parabens pelo treino!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Como voce esta se sentindo agora apos concluir esta sessao?")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (score in 1..5) {
                            OutlinedButton(
                                onClick = { postWorkoutFeeling = score },
                                shape = CircleShape,
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (postWorkoutFeeling == score) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Text("$score")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onFinishWorkout(postWorkoutFeeling)
                    },
                    modifier = Modifier.testTag("confirm_finish_workout_button")
                ) {
                    Text("Salvar no historico")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
