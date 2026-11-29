package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.MonthlyChartPoint
import kotlin.math.abs

@Composable
fun WeeklyWorkoutsBarChart(
    weeklyCounts: List<Int>,
    weeklyGoal: Int,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val goalColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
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
                Column {
                    Text(
                        text = "Consistencia semanal",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Treinos concluidos por semana vs meta ($weeklyGoal/sem)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val maxVal = maxOf(weeklyGoal, weeklyCounts.maxOrNull() ?: 0, 4)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val barCount = weeklyCounts.size.coerceAtLeast(1)
                val slotWidth = size.width / barCount
                val barWidth = (slotWidth * 0.44f).coerceAtMost(48f)
                val chartHeight = size.height - 16f

                // Dashed goal line
                val goalY = chartHeight - (weeklyGoal.toFloat() / maxVal.toFloat()) * (chartHeight - 12f)
                drawLine(
                    color = goalColor.copy(alpha = 0.7f),
                    start = Offset(0f, goalY),
                    end = Offset(size.width, goalY),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )

                weeklyCounts.forEachIndexed { index, count ->
                    val centerX = slotWidth * index + slotWidth / 2f
                    val left = centerX - barWidth / 2f

                    // Track pillar
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(left, 8f),
                        size = Size(barWidth, chartHeight - 8f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )

                    if (count > 0) {
                        val fillRatio = (count.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                        val fillHeight = (chartHeight - 8f) * fillRatio
                        drawRoundRect(
                            color = if (count >= weeklyGoal) goalColor else barColor,
                            topLeft = Offset(left, chartHeight - fillHeight),
                            size = Size(barWidth, fillHeight),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                weeklyCounts.forEachIndexed { index, count ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${count}x",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sem ${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyMoodTrendChart(
    points: List<MonthlyChartPoint>,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.secondary
    val fillStart = MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
    val fillEnd = MaterialTheme.colorScheme.secondary.copy(alpha = 0.02f)
    val trainDotColor = MaterialTheme.colorScheme.primary
    val restDotColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    var selectedPoint by remember(points) { mutableStateOf(points.lastOrNull()) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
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
                        text = "Evolucao do humor no mes",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pontos terracota indicam dias com treino",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (points.isEmpty()) {
                Text(
                    text = "Registre seu humor diario para visualizar a curva emocional deste mes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                var plottedPositions by remember(points) { mutableStateOf<List<Pair<Offset, MonthlyChartPoint>>>(emptyList()) }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                val nearest = plottedPositions.minByOrNull { abs(it.first.x - offset.x) }
                                if (nearest != null) {
                                    selectedPoint = nearest.second
                                }
                            }
                        }
                ) {
                    val leftPad = 18f
                    val rightPad = 18f
                    val topPad = 18f
                    val bottomPad = 20f
                    val usableWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                    // Horizontal grid levels 1..5
                    for (level in 1..5) {
                        val ratio = (level - 1) / 4f
                        val y = topPad + usableHeight * (1f - ratio)
                        drawLine(
                            color = gridColor.copy(alpha = 0.6f),
                            start = Offset(leftPad, y),
                            end = Offset(size.width - rightPad, y),
                            strokeWidth = 1.5f
                        )
                    }

                    val coords = points.mapIndexed { idx, pt ->
                        val x = if (points.size == 1) {
                            leftPad + usableWidth / 2f
                        } else {
                            leftPad + (idx.toFloat() / (points.size - 1).toFloat()) * usableWidth
                        }
                        val normMood = ((pt.moodScore - 1f) / 4f).coerceIn(0f, 1f)
                        val y = topPad + usableHeight * (1f - normMood)
                        Offset(x, y) to pt
                    }
                    plottedPositions = coords

                    if (coords.size >= 2) {
                        val linePath = Path().apply {
                            moveTo(coords.first().first.x, coords.first().first.y)
                            for (i in 0 until coords.size - 1) {
                                val p0 = coords[i].first
                                val p1 = coords[i + 1].first
                                val midX = (p0.x + p1.x) / 2f
                                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                            }
                        }
                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(coords.last().first.x, topPad + usableHeight)
                            lineTo(coords.first().first.x, topPad + usableHeight)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(fillStart, fillEnd),
                                startY = topPad,
                                endY = topPad + usableHeight
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    coords.forEach { (pos, pt) ->
                        val isSelected = selectedPoint?.dateKey == pt.dateKey
                        val dotColor = if (pt.trained) trainDotColor else restDotColor
                        if (isSelected) {
                            drawCircle(
                                color = dotColor.copy(alpha = 0.24f),
                                radius = 16f,
                                center = pos
                            )
                        }
                        drawCircle(
                            color = Color.White,
                            radius = if (isSelected) 9f else 7f,
                            center = pos
                        )
                        drawCircle(
                            color = dotColor,
                            radius = if (isSelected) 7f else 5f,
                            center = pos
                        )
                    }
                }

                selectedPoint?.let { pt ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dia ${pt.dayOfMonth} • Humor ${pt.moodScore.toInt()}/5 • Energia ${pt.energyScore.toInt()}/5",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (pt.trained) "Com treino" else "Descanso",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pt.trained) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoodWorkoutCorrelationCard(
    avgMoodOnWorkoutDays: Float?,
    avgMoodOnRestDays: Float?,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Treino x Bem-estar emocional",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Comparativo da sua media de humor em dias ativos versus dias de pausa.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricComparisonPill(
                    label = "Dias com treino",
                    valueText = avgMoodOnWorkoutDays?.let { "%.1f / 5".format(it) } ?: "Sem dados",
                    fillFraction = (avgMoodOnWorkoutDays ?: 0f) / 5f,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricComparisonPill(
                    label = "Dias de descanso",
                    valueText = avgMoodOnRestDays?.let { "%.1f / 5".format(it) } ?: "Sem dados",
                    fillFraction = (avgMoodOnRestDays ?: 0f) / 5f,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricComparisonPill(
    label: String,
    valueText: String,
    fillFraction: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge,
                color = accentColor
            )
            Spacer(Modifier.height(8.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            ) {
                drawRoundRect(
                    color = trackColor,
                    size = size,
                    cornerRadius = CornerRadius(6f, 6f)
                )
                if (fillFraction > 0f) {
                    drawRoundRect(
                        color = accentColor,
                        size = Size(size.width * fillFraction.coerceIn(0f, 1f), size.height),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
    }
}
