package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WorkoutEnvironment
import com.example.ui.components.MonthlyMoodTrendChart
import com.example.ui.components.MoodWorkoutCorrelationCard
import com.example.ui.components.WeeklyWorkoutsBarChart
import com.example.ui.viewmodel.MonthlyReportSummary

@Composable
fun ReportsAndProfileScreen(
    report: MonthlyReportSummary,
    monthOffset: Int,
    profileState: UiState<UserProfile>,
    showEditProfileDialog: Boolean,
    onDismissEditProfileDialog: () -> Unit,
    onOpenEditProfileDialog: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onSaveProfile: (displayName: String, weeklyGoal: Int, env: WorkoutEnvironment) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { "Giovanna" } ?: "Giovanna"
    val weeklyGoal = (profile?.weeklyWorkoutGoal ?: 4L).toInt().coerceIn(1, 7)
    val preferredEnv = WorkoutEnvironment.fromWire(profile?.preferredEnvironment)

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
                        text = "Relatorio Mensal",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Acompanhe sua evolucao fisica e emocional mes a mes, $displayName.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Month Picker Header
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onShiftMonth(-1) },
                            enabled = monthOffset > -12,
                            modifier = Modifier.testTag("previous_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Mes anterior"
                            )
                        }
                        Text(
                            text = report.monthLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = { onShiftMonth(1) },
                            enabled = monthOffset < 0,
                            modifier = Modifier.testTag("next_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Proximo mes"
                            )
                        }
                    }
                }
            }

            // KPI Summary Grid (2x2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReportKpiCard(
                            title = "Treinos no mes",
                            value = "${report.totalWorkouts}",
                            subtitle = "${report.gymWorkouts} acad. • ${report.homeWorkouts} casa",
                            modifier = Modifier.weight(1f)
                        )
                        ReportKpiCard(
                            title = "Tempo ativo",
                            value = "${report.totalMinutes} min",
                            subtitle = "${report.totalSets} series concluidas",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReportKpiCard(
                            title = "Humor medio",
                            value = report.averageMood?.let { "%.1f / 5".format(it) } ?: "--",
                            subtitle = "${report.moodEntriesInMonth.size} check-ins no mes",
                            modifier = Modifier.weight(1f)
                        )
                        ReportKpiCard(
                            title = "Meta semanal",
                            value = "${weeklyGoal}x / sem",
                            subtitle = "Foco: ${preferredEnv.labelPt}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Motivational Insight Card
            item {
                val insightMessage = when {
                    report.totalWorkouts >= weeklyGoal * 3 ->
                        "$displayName, sua constancia este mes esta brilhante! Estudos mostram que manter 3 a 5 sessoes semanais fortalece o equilibrio emocional."
                    report.totalWorkouts > 0 ->
                        "Cada treino soma, $displayName! Voce ja registrou ${report.totalWorkouts} sessao(oes) neste mes. Continue respeitando seu ritmo e descanso."
                    else ->
                        "Que tal iniciar com um treino leve de 20 minutos em casa ou na academia para inaugurar os graficos de ${report.monthLabel}?"
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = insightMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Weekly Consistency Bar Chart
            item {
                WeeklyWorkoutsBarChart(
                    weeklyCounts = report.weeklyWorkoutCounts,
                    weeklyGoal = weeklyGoal
                )
            }

            // Monthly Mood Trend Chart
            item {
                MonthlyMoodTrendChart(points = report.moodPoints)
            }

            // Mood vs Workout Correlation Card
            item {
                MoodWorkoutCorrelationCard(
                    avgMoodOnWorkoutDays = report.averageMoodOnWorkoutDays,
                    avgMoodOnRestDays = report.averageMoodOnRestDays
                )
            }

            // Editable Profile & Sign Out Card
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Nome personalizavel • Meta de ${weeklyGoal}x/semana",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onOpenEditProfileDialog,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("edit_profile_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Editar perfil")
                            }

                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Sair da conta",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Sair")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            initialName = displayName,
            initialGoal = weeklyGoal,
            initialEnvironment = preferredEnv,
            onDismiss = onDismissEditProfileDialog,
            onConfirm = { newName, newGoal, newEnv ->
                onSaveProfile(newName, newGoal, newEnv)
                onDismissEditProfileDialog()
            }
        )
    }
}

@Composable
private fun ReportKpiCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialGoal: Int,
    initialEnvironment: WorkoutEnvironment,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, WorkoutEnvironment) -> Unit
) {
    var nameInput by remember { mutableStateOf(initialName) }
    var goalInput by remember { mutableIntStateOf(initialGoal) }
    var envInput by remember { mutableStateOf(initialEnvironment) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Personalizar perfil") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 40) nameInput = it },
                    label = { Text("Nome exibido no aplicativo") },
                    singleLine = true,
                    supportingText = { Text("Padrao: Giovanna (${nameInput.trim().length}/40)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Meta semanal: ${goalInput}x treinos",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (g in 1..7) {
                            val selected = g == goalInput
                            OutlinedButton(
                                onClick = { goalInput = g },
                                shape = CircleShape,
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Text("$g")
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Preferencia de treino",
                        style = MaterialTheme.typography.titleSmall
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        WorkoutEnvironment.entries.forEachIndexed { idx, env ->
                            SegmentedButton(
                                selected = envInput == env,
                                onClick = { envInput = env },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                            ) {
                                Text(env.labelPt)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(nameInput.trim(), goalInput, envInput) },
                enabled = nameInput.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_profile_dialog_button")
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
