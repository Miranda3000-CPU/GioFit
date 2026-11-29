package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ExerciseAnimationType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ExerciseGifAnimation(
    animationType: ExerciseAnimationType,
    inhaleCue: String,
    exhaleCue: String,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember(animationType) { mutableStateOf(true) }
    val infiniteTransition = rememberInfiniteTransition(label = "exercise_gif")
    val animatedPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "exercise_phase"
    )
    val phase = if (isPlaying) animatedPhase else 0.5f
    val isInhalePhase = phase < 0.5f

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val bodyColor = MaterialTheme.colorScheme.onSurface
    val surfaceLineColor = MaterialTheme.colorScheme.outline

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceContainerLowest,
                                MaterialTheme.colorScheme.surfaceContainer
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Floor / Studio baseline
                    val floorY = size.height * 0.84f
                    drawLine(
                        color = surfaceLineColor.copy(alpha = 0.5f),
                        start = Offset(size.width * 0.08f, floorY),
                        end = Offset(size.width * 0.92f, floorY),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                    // Soft organic mat
                    drawRoundRect(
                        color = secondaryColor.copy(alpha = 0.18f),
                        topLeft = Offset(size.width * 0.14f, floorY - 7f),
                        size = Size(size.width * 0.72f, 10f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    when (animationType) {
                        ExerciseAnimationType.SQUAT -> drawSquat(phase, floorY, primaryColor, secondaryColor, bodyColor)
                        ExerciseAnimationType.HIP_THRUST -> drawHipThrust(phase, floorY, primaryColor, secondaryColor, tertiaryColor, bodyColor)
                        ExerciseAnimationType.LUNGE -> drawLunge(phase, floorY, primaryColor, secondaryColor, bodyColor)
                        ExerciseAnimationType.ROMANIAN_DEADLIFT -> drawRdl(phase, floorY, primaryColor, secondaryColor, bodyColor)
                        ExerciseAnimationType.GLUTE_KICKBACK -> drawKickback(phase, floorY, primaryColor, secondaryColor, bodyColor)
                        ExerciseAnimationType.ROW -> drawRow(phase, floorY, primaryColor, secondaryColor, bodyColor)
                        ExerciseAnimationType.SHOULDER_PRESS -> drawShoulderPress(phase, floorY, primaryColor, secondaryColor, bodyColor)
                        ExerciseAnimationType.PUSH_UP -> drawPushUp(phase, floorY, primaryColor, secondaryColor, bodyColor)
                        ExerciseAnimationType.PLANK -> drawPlank(phase, floorY, primaryColor, secondaryColor, bodyColor)
                        ExerciseAnimationType.CAT_COW -> drawCatCow(phase, floorY, primaryColor, secondaryColor, bodyColor)
                    }
                }

                // Loop badge & Play/Pause control
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isInhalePhase) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = null,
                                tint = if (isInhalePhase) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isInhalePhase) "INSPIRE" else "EXPIRE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isInhalePhase) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                            )
                        }
                    }

                    FilledTonalIconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("toggle_exercise_animation_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar animacao" else "Reproduzir animacao"
                        )
                    }
                }
            }

            // Dynamic breathing instruction synchronized with animation phase
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isInhalePhase) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isInhalePhase) "Respiracao: $inhaleCue" else "Respiracao: $exhaleCue",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawJoint(center: Offset, color: Color, radius: Float = 9f) {
    drawCircle(color = color, radius = radius, center = center)
    drawCircle(color = Color.White.copy(alpha = 0.85f), radius = radius * 0.4f, center = center)
}

private fun DrawScope.drawHead(center: Offset, bodyColor: Color, accent: Color, radius: Float = 16f) {
    drawCircle(color = accent.copy(alpha = 0.25f), radius = radius + 4f, center = center)
    drawCircle(color = bodyColor, radius = radius, center = center)
    // Hair bun aesthetic detail
    drawCircle(
        color = bodyColor,
        radius = radius * 0.42f,
        center = Offset(center.x - radius * 0.85f, center.y - radius * 0.35f)
    )
}

private fun DrawScope.drawLimb(start: Offset, end: Offset, color: Color, width: Float = 13f) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSquat(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    val ankle = Offset(cx - 10f, floorY - 6f)
    val knee = Offset(cx + 12f + phase * 24f, floorY - 66f + phase * 10f)
    val hip = Offset(cx - 8f - phase * 30f, floorY - 126f + phase * 56f)
    val shoulder = Offset(cx + 2f + phase * 14f, hip.y - 68f + phase * 10f)
    val head = Offset(shoulder.x + 6f, shoulder.y - 24f)
    val hand = Offset(shoulder.x + 36f + phase * 16f, shoulder.y + 18f - phase * 12f)

    // Motion arc cue
    drawLine(
        color = secondary.copy(alpha = 0.35f),
        start = Offset(cx - 38f, floorY - 126f),
        end = Offset(cx - 38f, floorY - 70f),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
    drawLimb(ankle, knee, primary)
    drawLimb(knee, hip, primary)
    drawLimb(hip, shoulder, body, 15f)
    drawLimb(shoulder, hand, secondary, 10f)
    drawHead(head, body, primary)
    drawJoint(hip, secondary)
    drawJoint(knee, primary)
}

private fun DrawScope.drawHipThrust(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    // Bench support on left
    drawRoundRect(
        color = tertiary.copy(alpha = 0.35f),
        topLeft = Offset(cx - 120f, floorY - 58f),
        size = Size(52f, 56f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    val shoulder = Offset(cx - 72f, floorY - 62f)
    val head = Offset(shoulder.x - 24f, shoulder.y - 14f)
    val hip = Offset(cx - 4f, floorY - 24f - phase * 48f)
    val knee = Offset(cx + 68f, floorY - 68f)
    val ankle = Offset(cx + 78f, floorY - 6f)

    drawLimb(shoulder, hip, body, 15f)
    drawLimb(hip, knee, primary, 14f)
    drawLimb(knee, ankle, primary, 13f)
    // Barbell / weight indicator at hip
    drawCircle(color = secondary, radius = 13f, center = Offset(hip.x, hip.y - 8f))
    drawHead(head, body, primary, 14f)
    drawJoint(hip, secondary, 10f)
}

private fun DrawScope.drawLunge(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    val drop = phase * 48f
    val frontAnkle = Offset(cx + 46f, floorY - 6f)
    val frontKnee = Offset(cx + 52f, floorY - 64f + drop * 0.2f)
    val hip = Offset(cx, floorY - 124f + drop)
    val backKnee = Offset(cx - 42f, floorY - 62f + drop * 0.85f)
    val backAnkle = Offset(cx - 72f, floorY - 6f)
    val shoulder = Offset(hip.x + 4f, hip.y - 68f)
    val head = Offset(shoulder.x + 2f, shoulder.y - 24f)

    drawLimb(backAnkle, backKnee, secondary, 12f)
    drawLimb(backKnee, hip, secondary, 13f)
    drawLimb(frontAnkle, frontKnee, primary, 13f)
    drawLimb(frontKnee, hip, primary, 14f)
    drawLimb(hip, shoulder, body, 15f)
    drawLimb(shoulder, Offset(shoulder.x, shoulder.y + 44f), primary, 10f)
    drawHead(head, body, primary)
    drawJoint(hip, secondary)
    drawJoint(frontKnee, primary)
}

private fun DrawScope.drawRdl(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    val ankle = Offset(cx - 6f, floorY - 6f)
    val knee = Offset(cx - 4f, floorY - 64f)
    val hip = Offset(cx - 10f - phase * 26f, floorY - 124f + phase * 8f)
    val angle = (1f - phase) * (PI.toFloat() / 2.2f) + phase * 0.18f
    val torsoLen = 74f
    val shoulder = Offset(hip.x + cos(angle) * torsoLen, hip.y - sin(angle) * torsoLen)
    val head = Offset(shoulder.x + cos(angle) * 24f, shoulder.y - sin(angle) * 24f)
    val hand = Offset(shoulder.x + 4f, shoulder.y + 52f)

    drawLimb(ankle, knee, primary)
    drawLimb(knee, hip, primary)
    drawLimb(hip, shoulder, body, 15f)
    drawLimb(shoulder, hand, secondary, 10f)
    // Dumbbell
    drawRoundRect(
        color = secondary,
        topLeft = Offset(hand.x - 14f, hand.y - 6f),
        size = Size(28f, 12f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawHead(head, body, primary, 15f)
    drawJoint(hip, secondary)
}

private fun DrawScope.drawKickback(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    // 4-point kneeling posture
    val hand = Offset(cx + 46f, floorY - 6f)
    val shoulder = Offset(cx + 42f, floorY - 66f)
    val head = Offset(shoulder.x + 22f, shoulder.y - 12f)
    val hip = Offset(cx - 26f, floorY - 68f)
    val supportKnee = Offset(cx - 28f, floorY - 6f)
    val supportFoot = Offset(cx - 66f, floorY - 6f)

    // Active kicking leg
    val activeKnee = Offset(cx - 44f - phase * 42f, floorY - 36f - phase * 58f)
    val activeFoot = Offset(activeKnee.x - 18f - phase * 26f, activeKnee.y - 26f - phase * 22f)

    drawLimb(supportFoot, supportKnee, secondary.copy(alpha = 0.6f), 11f)
    drawLimb(supportKnee, hip, secondary.copy(alpha = 0.6f), 12f)
    drawLimb(hand, shoulder, body, 10f)
    drawLimb(hip, shoulder, body, 14f)
    drawLimb(hip, activeKnee, primary, 13f)
    drawLimb(activeKnee, activeFoot, primary, 12f)
    drawHead(head, body, primary, 14f)
    drawJoint(hip, secondary)
}

private fun DrawScope.drawRow(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    val ankle = Offset(cx - 18f, floorY - 6f)
    val knee = Offset(cx - 10f, floorY - 62f)
    val hip = Offset(cx - 24f, floorY - 118f)
    val shoulder = Offset(cx + 38f, floorY - 148f)
    val head = Offset(shoulder.x + 22f, shoulder.y - 10f)
    val elbow = Offset(shoulder.x - phase * 26f, shoulder.y + 34f - phase * 22f)
    val hand = Offset(elbow.x + 8f, elbow.y + 32f - phase * 10f)

    drawLimb(ankle, knee, secondary, 12f)
    drawLimb(knee, hip, secondary, 13f)
    drawLimb(hip, shoulder, body, 15f)
    drawLimb(shoulder, elbow, primary, 11f)
    drawLimb(elbow, hand, primary, 10f)
    drawCircle(color = primary, radius = 10f, center = hand)
    drawHead(head, body, primary, 15f)
    drawJoint(shoulder, secondary)
}

private fun DrawScope.drawShoulderPress(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    val hip = Offset(cx, floorY - 82f)
    val shoulder = Offset(cx, floorY - 146f)
    val head = Offset(cx, shoulder.y - 24f)

    val elbowOffsetX = 36f - phase * 10f
    val elbowY = shoulder.y + 8f - phase * 34f
    val handOffsetX = 42f - phase * 14f
    val handY = shoulder.y - 16f - phase * 62f

    // Legs seated/standing base
    drawLimb(Offset(cx - 16f, floorY - 6f), Offset(cx - 12f, hip.y), secondary, 12f)
    drawLimb(Offset(cx + 16f, floorY - 6f), Offset(cx + 12f, hip.y), secondary, 12f)
    drawLimb(hip, shoulder, body, 16f)

    // Left & Right arms
    val lElbow = Offset(cx - elbowOffsetX, elbowY)
    val lHand = Offset(cx - handOffsetX, handY)
    val rElbow = Offset(cx + elbowOffsetX, elbowY)
    val rHand = Offset(cx + handOffsetX, handY)

    drawLimb(shoulder, lElbow, primary, 11f)
    drawLimb(lElbow, lHand, primary, 10f)
    drawLimb(shoulder, rElbow, primary, 11f)
    drawLimb(rElbow, rHand, primary, 10f)
    drawCircle(color = secondary, radius = 9f, center = lHand)
    drawCircle(color = secondary, radius = 9f, center = rHand)
    drawHead(head, body, primary, 15f)
}

private fun DrawScope.drawPushUp(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    // Inclined bench on right
    drawRoundRect(
        color = secondary.copy(alpha = 0.28f),
        topLeft = Offset(cx + 50f, floorY - 46f),
        size = Size(56f, 44f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    val feet = Offset(cx - 95f, floorY - 6f)
    val hand = Offset(cx + 68f, floorY - 48f)
    val drop = phase * 30f
    val shoulder = Offset(cx + 52f + phase * 6f, floorY - 92f + drop)
    val hip = Offset(cx - 22f, floorY - 52f + drop * 0.5f)
    val head = Offset(shoulder.x + 22f, shoulder.y - 12f)
    val elbow = Offset(shoulder.x - 16f, (shoulder.y + hand.y) / 2f + 6f)

    drawLimb(feet, hip, secondary, 12f)
    drawLimb(hip, shoulder, body, 14f)
    drawLimb(shoulder, elbow, primary, 11f)
    drawLimb(elbow, hand, primary, 10f)
    drawHead(head, body, primary, 14f)
    drawJoint(shoulder, secondary)
}

private fun DrawScope.drawPlank(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    val breatheOffset = sin(phase * PI.toFloat()) * 5f
    val toes = Offset(cx - 95f, floorY - 6f)
    val hip = Offset(cx - 18f, floorY - 52f - breatheOffset)
    val shoulder = Offset(cx + 56f, floorY - 54f - breatheOffset)
    val elbow = Offset(cx + 60f, floorY - 8f)
    val forearm = Offset(cx + 84f, floorY - 8f)
    val head = Offset(shoulder.x + 24f, shoulder.y - 6f)

    // Core stability highlight aura
    drawCircle(
        color = secondary.copy(alpha = 0.22f + phase * 0.18f),
        radius = 24f + phase * 8f,
        center = hip
    )

    drawLimb(toes, hip, primary, 12f)
    drawLimb(hip, shoulder, body, 14f)
    drawLimb(shoulder, elbow, primary, 11f)
    drawLimb(elbow, forearm, primary, 10f)
    drawHead(head, body, primary, 14f)
    drawJoint(hip, secondary)
}

private fun DrawScope.drawCatCow(
    phase: Float,
    floorY: Float,
    primary: Color,
    secondary: Color,
    body: Color
) {
    val cx = size.width * 0.5f
    val knee = Offset(cx - 56f, floorY - 6f)
    val foot = Offset(cx - 94f, floorY - 6f)
    val hand = Offset(cx + 56f, floorY - 6f)
    val hip = Offset(cx - 54f, floorY - 68f)
    val shoulder = Offset(cx + 54f, floorY - 68f)

    // Spine arch curve smoothly oscillates between Cow (dip) and Cat (arch)
    val archOffset = (phase - 0.5f) * 60f
    val spineMid = Offset(cx, floorY - 68f - archOffset)
    val head = Offset(shoulder.x + 24f, shoulder.y - 16f + archOffset * 0.35f)

    drawLimb(foot, knee, secondary, 11f)
    drawLimb(knee, hip, secondary, 12f)
    drawLimb(hand, shoulder, secondary, 11f)

    val spinePath = Path().apply {
        moveTo(hip.x, hip.y)
        quadraticTo(spineMid.x, spineMid.y, shoulder.x, shoulder.y)
    }
    drawPath(
        path = spinePath,
        color = primary,
        style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawHead(head, body, primary, 14f)
    drawJoint(spineMid, secondary, 8f)
}
