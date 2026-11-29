package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import com.example.model.ExerciseAnimationType
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

enum class AvatarPoseMode {
    WELCOME_WAVE,
    EXERCISE
}

private object AvatarPalette {
    // Pele morena quente com iluminacao 3D em camadas
    val SkinHighlight = Color(0xFFE5B395)
    val SkinMid = Color(0xFFC98D6C)
    val SkinShadow = Color(0xFF9C6649)
    val SkinBack = Color(0xFFA87053)
    val CheekBlush = Color(0xFFD97E6A)

    // Cabelo castanho-escuro ondulado curto com brilho volumetrico
    val HairDeep = Color(0xFF231612)
    val HairMid = Color(0xFF3A251D)
    val HairHighlight = Color(0xFF5E3F32)

    // Conjunto esportivo Terracota & Salvia
    val TopHighlight = Color(0xFFDF856B)
    val TopMid = Color(0xFFC46D53)
    val TopShadow = Color(0xFF8E4632)

    val LeggingHighlight = Color(0xFF8AA890)
    val LeggingMid = Color(0xFF6B8471)
    val LeggingShadow = Color(0xFF475D4C)
    val LeggingBack = Color(0xFF526A58)

    // Tenis e acessorios
    val ShoeCream = Color(0xFFFAF5EE)
    val ShoeSole = Color(0xFFC46D53)
    val EquipmentSage = Color(0xFF5A7360)
    val EquipmentWood = Color(0xFFD6B9A3)
    val OutlineSoft = Color(0xFF2D2420).copy(alpha = 0.22f)
}

@Composable
fun WellnessAvatarCanvas(
    poseMode: AvatarPoseMode,
    animationType: ExerciseAnimationType = ExerciseAnimationType.SQUAT,
    isPlaying: Boolean = true,
    onPhaseChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_3d_motion")
    val rawCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (poseMode == AvatarPoseMode.WELCOME_WAVE) 3200 else 2800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "raw_cycle"
    )

    val cycle = if (isPlaying) rawCycle else 0.25f
    // Smooth cosine wave: 0 -> 1 -> 0 with gentle deceleration at extremes
    val smoothPhase = (0.5f - 0.5f * cos(cycle * 2f * PI.toFloat())).coerceIn(0f, 1f)
    // Secondary follow-through wave slightly delayed for hair bounce & breathing
    val hairLag = sin((cycle - 0.08f) * 2f * PI.toFloat())
    val blinkOpen = !((cycle > 0.88f && cycle < 0.93f))
    val isInhale = cycle < 0.5f
    LaunchedEffect(isInhale, onPhaseChanged) {
        onPhaseChanged?.invoke(isInhale)
    }

    Canvas(modifier = modifier) {
        val floorY = size.height * 0.86f
        val scale = (minOf(size.width, size.height) / 230f).coerceIn(0.62f, 1.55f)

        // Studio warm halo behind avatar
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    AvatarPalette.TopHighlight.copy(alpha = 0.16f),
                    AvatarPalette.LeggingHighlight.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.minDimension * 0.52f
            ),
            radius = size.minDimension * 0.52f,
            center = Offset(size.width * 0.5f, size.height * 0.45f)
        )

        // Organic layered sage yoga mat
        val matLeft = size.width * 0.14f
        val matWidth = size.width * 0.72f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    AvatarPalette.LeggingHighlight.copy(alpha = 0.38f),
                    AvatarPalette.LeggingShadow.copy(alpha = 0.26f)
                ),
                startY = floorY - 6f * scale,
                endY = floorY + 8f * scale
            ),
            topLeft = Offset(matLeft, floorY - 5f * scale),
            size = Size(matWidth, 11f * scale),
            cornerRadius = CornerRadius(6f * scale, 6f * scale)
        )

        if (poseMode == AvatarPoseMode.WELCOME_WAVE) {
            drawWelcomeWavePose(
                phase = smoothPhase,
                hairLag = hairLag,
                blinkOpen = blinkOpen,
                floorY = floorY,
                scale = scale
            )
        } else {
            when (animationType) {
                ExerciseAnimationType.SQUAT -> drawSquat3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.HIP_THRUST -> drawHipThrust3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.LUNGE -> drawLunge3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.ROMANIAN_DEADLIFT -> drawRdl3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.GLUTE_KICKBACK -> drawKickback3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.ROW -> drawRow3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.SHOULDER_PRESS -> drawShoulderPress3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.PUSH_UP -> drawPushUp3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.PLANK -> drawPlank3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
                ExerciseAnimationType.CAT_COW -> drawCatCow3D(smoothPhase, hairLag, blinkOpen, floorY, scale)
            }
        }
    }
}

private fun DrawScope.drawFloorShadow(cx: Float, floorY: Float, halfWidth: Float, scale: Float, alpha: Float = 0.22f) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF2D2420).copy(alpha = alpha),
                Color.Transparent
            ),
            center = Offset(cx, floorY + 1f * scale),
            radius = halfWidth
        ),
        topLeft = Offset(cx - halfWidth, floorY - 5f * scale),
        size = Size(halfWidth * 2f, 10f * scale)
    )
}

private fun DrawScope.drawLimb3D(
    start: Offset,
    end: Offset,
    thickness: Float,
    highlight: Color,
    mid: Color,
    shadow: Color
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val angle = atan2(dy, dx)
    val perpX = -sin(angle)
    val perpY = cos(angle)
    val midPt = Offset((start.x + end.x) * 0.5f, (start.y + end.y) * 0.5f)
    val lightStart = Offset(midPt.x - perpX * thickness * 0.55f, midPt.y - perpY * thickness * 0.55f)
    val lightEnd = Offset(midPt.x + perpX * thickness * 0.55f, midPt.y + perpY * thickness * 0.55f)

    // Soft outer rim shadow for depth separation
    drawLine(
        color = AvatarPalette.OutlineSoft,
        start = start,
        end = end,
        strokeWidth = thickness + 2.5f,
        cap = StrokeCap.Round
    )
    // Main volumetric cylinder gradient
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(highlight, mid, shadow),
            start = lightStart,
            end = lightEnd
        ),
        start = start,
        end = end,
        strokeWidth = thickness,
        cap = StrokeCap.Round
    )
    // Subtle specular highlight along upper edge
    val specOffset = Offset(-perpX * thickness * 0.18f, -perpY * thickness * 0.18f)
    drawLine(
        color = Color.White.copy(alpha = 0.20f),
        start = start + specOffset,
        end = end + specOffset,
        strokeWidth = thickness * 0.22f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSneaker3D(
    ankle: Offset,
    facingRight: Boolean,
    scale: Float,
    isBack: Boolean = false
) {
    val dir = if (facingRight) 1f else -1f
    val shoeW = 20f * scale
    val shoeH = 9f * scale
    val left = if (facingRight) ankle.x - 6f * scale else ankle.x - shoeW + 6f * scale
    val top = ankle.y - shoeH * 0.55f

    drawRoundRect(
        color = if (isBack) AvatarPalette.LeggingBack else AvatarPalette.ShoeCream,
        topLeft = Offset(left, top),
        size = Size(shoeW, shoeH),
        cornerRadius = CornerRadius(5f * scale, 5f * scale)
    )
    drawRoundRect(
        color = if (isBack) AvatarPalette.TopShadow else AvatarPalette.ShoeSole,
        topLeft = Offset(left, top + shoeH - 3f * scale),
        size = Size(shoeW, 3.5f * scale),
        cornerRadius = CornerRadius(3f * scale, 3f * scale)
    )
    // Tiny lace highlight
    if (!isBack) {
        drawLine(
            color = AvatarPalette.TopMid.copy(alpha = 0.55f),
            start = Offset(ankle.x + dir * 2f * scale, top + 2.5f * scale),
            end = Offset(ankle.x + dir * 8f * scale, top + 4f * scale),
            strokeWidth = 1.6f * scale,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawShortWavyHairBack(
    headCenter: Offset,
    headRadius: Float,
    hairLag: Float,
    facingRight: Boolean,
    scale: Float
) {
    val swayX = hairLag * 4.5f * scale
    val backOffset = if (facingRight) -headRadius * 0.28f else headRadius * 0.28f
    val hairWidth = headRadius * 2.55f
    val hairHeight = headRadius * 2.55f

    // Layered wavy bob curls behind neck & ears (chin-to-shoulder length)
    val leftWave = Offset(headCenter.x + backOffset - hairWidth * 0.48f + swayX * 0.7f, headCenter.y + headRadius * 0.35f)
    val rightWave = Offset(headCenter.x + backOffset + hairWidth * 0.48f + swayX * 0.7f, headCenter.y + headRadius * 0.35f)

    // Back curly volume clusters
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AvatarPalette.HairMid, AvatarPalette.HairDeep),
            center = Offset(headCenter.x + backOffset * 0.6f, headCenter.y - headRadius * 0.1f),
            radius = hairWidth * 0.62f
        ),
        radius = headRadius * 1.24f,
        center = Offset(headCenter.x + backOffset * 0.4f + swayX * 0.25f, headCenter.y - headRadius * 0.12f)
    )

    // Wavy short curls left and right at jaw/neck level
    val curlOffsets = listOf(
        Offset(leftWave.x + 2f * scale, headCenter.y + headRadius * 0.15f) to headRadius * 0.56f,
        Offset(leftWave.x + 5f * scale + swayX, headCenter.y + headRadius * 0.68f) to headRadius * 0.58f,
        Offset(rightWave.x - 2f * scale, headCenter.y + headRadius * 0.15f) to headRadius * 0.56f,
        Offset(rightWave.x - 5f * scale + swayX, headCenter.y + headRadius * 0.68f) to headRadius * 0.58f,
        Offset(headCenter.x + backOffset + swayX, headCenter.y + headRadius * 0.92f) to headRadius * 0.64f
    )
    curlOffsets.forEach { (center, rad) ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AvatarPalette.HairHighlight, AvatarPalette.HairMid, AvatarPalette.HairDeep),
                center = Offset(center.x - rad * 0.25f, center.y - rad * 0.25f),
                radius = rad * 1.2f
            ),
            radius = rad,
            center = center
        )
    }

    // Soft wave contour at bottom of bob
    val wavePath = Path().apply {
        val baseY = headCenter.y + hairHeight * 0.46f
        moveTo(leftWave.x, headCenter.y + headRadius * 0.2f)
        quadraticTo(
            headCenter.x + backOffset + swayX,
            baseY + 8f * scale,
            rightWave.x,
            headCenter.y + headRadius * 0.2f
        )
        close()
    }
    drawPath(wavePath, color = AvatarPalette.HairDeep.copy(alpha = 0.88f))
}

private fun DrawScope.drawHeadAndWavyHair(
    headCenter: Offset,
    headRadius: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    facingRight: Boolean,
    frontFacing: Boolean = false,
    scale: Float
) {
    drawShortWavyHairBack(headCenter, headRadius, hairLag, facingRight && !frontFacing, scale)

    // 3D shaded head (morena skin with top-left warm highlight)
    drawCircle(
        color = AvatarPalette.OutlineSoft,
        radius = headRadius + 1.5f * scale,
        center = headCenter
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                AvatarPalette.SkinHighlight,
                AvatarPalette.SkinMid,
                AvatarPalette.SkinShadow
            ),
            center = Offset(headCenter.x - headRadius * 0.28f, headCenter.y - headRadius * 0.30f),
            radius = headRadius * 1.35f
        ),
        radius = headRadius,
        center = headCenter
    )

    // Front wavy bangs & side framing curls
    val sway = hairLag * 2.5f * scale
    val dir = if (frontFacing) 0f else if (facingRight) 1f else -1f

    // Top crown wave
    val topWave = Path().apply {
        moveTo(headCenter.x - headRadius * 0.96f, headCenter.y - headRadius * 0.15f)
        cubicTo(
            headCenter.x - headRadius * 0.65f, headCenter.y - headRadius * 1.18f,
            headCenter.x + headRadius * 0.65f, headCenter.y - headRadius * 1.15f,
            headCenter.x + headRadius * 0.96f, headCenter.y - headRadius * 0.15f
        )
        cubicTo(
            headCenter.x + headRadius * 0.45f, headCenter.y - headRadius * 0.60f,
            headCenter.x - headRadius * 0.20f, headCenter.y - headRadius * 0.38f,
            headCenter.x - headRadius * 0.96f, headCenter.y - headRadius * 0.15f
        )
        close()
    }
    drawPath(
        path = topWave,
        brush = Brush.linearGradient(
            colors = listOf(AvatarPalette.HairHighlight, AvatarPalette.HairMid, AvatarPalette.HairDeep),
            start = Offset(headCenter.x - headRadius * 0.5f, headCenter.y - headRadius),
            end = Offset(headCenter.x + headRadius * 0.6f, headCenter.y)
        )
    )

    // Side wavy lock framing the cheek (gives unmistakable short wavy hair silhouette)
    val lockSide = if (frontFacing) -1f else -dir
    val lockX = headCenter.x + lockSide * headRadius * 0.80f + sway * 0.6f
    val lockPath = Path().apply {
        moveTo(lockX, headCenter.y - headRadius * 0.42f)
        quadraticTo(
            lockX + lockSide * 7f * scale, headCenter.y + headRadius * 0.15f,
            lockX - lockSide * 2f * scale, headCenter.y + headRadius * 0.72f
        )
        quadraticTo(
            lockX + lockSide * 8f * scale, headCenter.y + headRadius * 1.02f,
            lockX + lockSide * 2f * scale, headCenter.y + headRadius * 1.16f
        )
    }
    drawPath(
        path = lockPath,
        color = AvatarPalette.HairMid,
        style = Stroke(width = 6.5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Glossy hair highlight arc
    drawArc(
        color = AvatarPalette.HairHighlight.copy(alpha = 0.65f),
        startAngle = 210f,
        sweepAngle = 75f,
        useCenter = false,
        topLeft = Offset(headCenter.x - headRadius * 0.72f, headCenter.y - headRadius * 0.88f),
        size = Size(headRadius * 1.4f, headRadius * 1.1f),
        style = Stroke(width = 2.6f * scale, cap = StrokeCap.Round)
    )

    // Expressive face details
    val faceShiftX = if (frontFacing) 0f else dir * headRadius * 0.34f
    val eyeY = headCenter.y + headRadius * 0.04f

    if (frontFacing) {
        val eyeGap = headRadius * 0.34f
        drawEye(Offset(headCenter.x - eyeGap, eyeY), blinkOpen, scale)
        drawEye(Offset(headCenter.x + eyeGap, eyeY), blinkOpen, scale)
        // Soft cheek blush
        drawCircle(
            color = AvatarPalette.CheekBlush.copy(alpha = 0.28f),
            radius = 3.6f * scale,
            center = Offset(headCenter.x - headRadius * 0.48f, headCenter.y + headRadius * 0.25f)
        )
        drawCircle(
            color = AvatarPalette.CheekBlush.copy(alpha = 0.28f),
            radius = 3.6f * scale,
            center = Offset(headCenter.x + headRadius * 0.48f, headCenter.y + headRadius * 0.25f)
        )
        // Gentle smile
        drawArc(
            color = AvatarPalette.HairDeep.copy(alpha = 0.82f),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(headCenter.x - 4.5f * scale, headCenter.y + headRadius * 0.24f),
            size = Size(9f * scale, 6f * scale),
            style = Stroke(width = 1.8f * scale, cap = StrokeCap.Round)
        )
    } else {
        drawEye(Offset(headCenter.x + faceShiftX, eyeY), blinkOpen, scale)
        drawCircle(
            color = AvatarPalette.CheekBlush.copy(alpha = 0.28f),
            radius = 3.2f * scale,
            center = Offset(headCenter.x + faceShiftX - dir * 3f * scale, headCenter.y + headRadius * 0.24f)
        )
        drawArc(
            color = AvatarPalette.HairDeep.copy(alpha = 0.80f),
            startAngle = if (facingRight) 10f else 50f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(headCenter.x + faceShiftX - 4f * scale, headCenter.y + headRadius * 0.24f),
            size = Size(8f * scale, 5f * scale),
            style = Stroke(width = 1.7f * scale, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawEye(center: Offset, isOpen: Boolean, scale: Float) {
    if (isOpen) {
        drawCircle(color = AvatarPalette.HairDeep, radius = 2.1f * scale, center = center)
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = 0.75f * scale,
            center = Offset(center.x - 0.6f * scale, center.y - 0.6f * scale)
        )
    } else {
        drawLine(
            color = AvatarPalette.HairDeep,
            start = Offset(center.x - 2.3f * scale, center.y),
            end = Offset(center.x + 2.3f * scale, center.y),
            strokeWidth = 1.6f * scale,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawTorsoAndWaist(
    hip: Offset,
    shoulder: Offset,
    scale: Float,
    widthMultiplier: Float = 1f
) {
    // High-waisted Sage Legging band + lower abdomen/skin + Terracotta Sports Top
    val dx = shoulder.x - hip.x
    val dy = shoulder.y - hip.y
    val midWaist = Offset(hip.x + dx * 0.34f, hip.y + dy * 0.34f)
    val cropBottom = Offset(hip.x + dx * 0.48f, hip.y + dy * 0.48f)

    // Pelvis / High-waisted Sage legging top
    drawLimb3D(
        start = hip,
        end = midWaist,
        thickness = 22f * scale * widthMultiplier,
        highlight = AvatarPalette.LeggingHighlight,
        mid = AvatarPalette.LeggingMid,
        shadow = AvatarPalette.LeggingShadow
    )
    // Subtle midriff skin band between high-waisted legging & terracotta top
    drawLimb3D(
        start = midWaist,
        end = cropBottom,
        thickness = 18.5f * scale * widthMultiplier,
        highlight = AvatarPalette.SkinHighlight,
        mid = AvatarPalette.SkinMid,
        shadow = AvatarPalette.SkinShadow
    )
    // Terracotta Sports Top
    drawLimb3D(
        start = cropBottom,
        end = shoulder,
        thickness = 22f * scale * widthMultiplier,
        highlight = AvatarPalette.TopHighlight,
        mid = AvatarPalette.TopMid,
        shadow = AvatarPalette.TopShadow
    )
}

private fun DrawScope.drawWelcomeWavePose(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    val breatheY = phase * 3.5f * scale

    drawFloorShadow(cx, floorY, 34f * scale, scale, 0.20f)

    // Standing balanced legs in sage leggings
    val lAnkle = Offset(cx - 12f * scale, floorY - 5f * scale)
    val rAnkle = Offset(cx + 12f * scale, floorY - 5f * scale)
    val lKnee = Offset(cx - 11f * scale, floorY - 40f * scale)
    val rKnee = Offset(cx + 11f * scale, floorY - 40f * scale)
    val lHip = Offset(cx - 8f * scale, floorY - 76f * scale - breatheY * 0.3f)
    val rHip = Offset(cx + 8f * scale, floorY - 76f * scale - breatheY * 0.3f)
    val hipCenter = Offset(cx, floorY - 78f * scale - breatheY * 0.3f)
    val shoulderCenter = Offset(cx, floorY - 128f * scale - breatheY)
    val neckTop = Offset(cx, shoulderCenter.y - 8f * scale)
    val headCenter = Offset(cx, neckTop.y - 16f * scale)

    // Legs & shoes
    drawLimb3D(lHip, lKnee, 14f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(lKnee, lAnkle, 11.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(lAnkle, facingRight = false, scale = scale)

    drawLimb3D(rHip, rKnee, 14f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(rKnee, rAnkle, 11.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(rAnkle, facingRight = true, scale = scale)

    // Left resting arm on waist
    val lShoulder = Offset(cx - 13f * scale, shoulderCenter.y + 3f * scale)
    val lElbow = Offset(cx - 22f * scale, shoulderCenter.y + 24f * scale)
    val lHand = Offset(cx - 11f * scale, hipCenter.y - 6f * scale)
    drawLimb3D(lShoulder, lElbow, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawLimb3D(lElbow, lHand, 8.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)

    // Torso
    drawTorsoAndWaist(hipCenter, shoulderCenter, scale, widthMultiplier = 1.15f)
    // Neck
    drawLimb3D(shoulderCenter, neckTop, 8.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)

    // Head with short wavy hair (front facing)
    drawHeadAndWavyHair(
        headCenter = headCenter,
        headRadius = 17.5f * scale,
        hairLag = hairLag,
        blinkOpen = blinkOpen,
        facingRight = true,
        frontFacing = true,
        scale = scale
    )

    // Right arm waving gently
    val waveAngle = (phase - 0.5f) * 0.45f
    val rShoulder = Offset(cx + 13f * scale, shoulderCenter.y + 3f * scale)
    val rElbow = Offset(cx + 27f * scale, shoulderCenter.y - 6f * scale)
    val rHand = Offset(
        rElbow.x + 11f * scale + sin(waveAngle) * 10f * scale,
        rElbow.y - 20f * scale + cos(waveAngle) * 2f * scale
    )
    drawLimb3D(rShoulder, rElbow, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawLimb3D(rElbow, rHand, 8.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawCircle(
        brush = Brush.radialGradient(listOf(AvatarPalette.SkinHighlight, AvatarPalette.SkinMid)),
        radius = 4.6f * scale,
        center = rHand
    )
}

private fun DrawScope.drawSquat3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    val bAnkle = Offset(cx - 12f * scale, floorY - 5f * scale)
    val bKnee = Offset(cx + 8f * scale + phase * 22f * scale, floorY - 52f * scale + phase * 8f * scale)
    val fAnkle = Offset(cx - 4f * scale, floorY - 5f * scale)
    val fKnee = Offset(cx + 16f * scale + phase * 24f * scale, floorY - 52f * scale + phase * 8f * scale)

    val hip = Offset(cx - 6f * scale - phase * 28f * scale, floorY - 102f * scale + phase * 46f * scale)
    val shoulder = Offset(cx + 2f * scale + phase * 12f * scale, hip.y - 54f * scale + phase * 8f * scale)
    val head = Offset(shoulder.x + 5f * scale, shoulder.y - 20f * scale)

    val bHand = Offset(shoulder.x + 28f * scale + phase * 14f * scale, shoulder.y + 12f * scale - phase * 10f * scale)
    val fHand = Offset(shoulder.x + 32f * scale + phase * 16f * scale, shoulder.y + 16f * scale - phase * 12f * scale)

    drawFloorShadow(cx - phase * 10f * scale, floorY, (32f + phase * 10f) * scale, scale)

    // Back leg + back arm (depth occluded)
    drawLimb3D(hip, bKnee, 14.5f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawLimb3D(bKnee, bAnkle, 11.5f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawSneaker3D(bAnkle, facingRight = true, scale = scale, isBack = true)
    drawLimb3D(shoulder, bHand, 9f * scale, AvatarPalette.SkinBack, AvatarPalette.SkinShadow, AvatarPalette.SkinShadow)

    // Torso & Head
    drawTorsoAndWaist(hip, shoulder, scale)
    drawHeadAndWavyHair(head, 16f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)

    // Front leg & arm
    drawLimb3D(hip, fKnee, 15.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(fKnee, fAnkle, 12f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(fAnkle, facingRight = true, scale = scale)
    drawLimb3D(shoulder, fHand, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawCircle(color = AvatarPalette.SkinHighlight, radius = 4.5f * scale, center = fHand)
}

private fun DrawScope.drawHipThrust3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    // Sculpted 3D bench
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(AvatarPalette.EquipmentWood, AvatarPalette.EquipmentWood.copy(alpha = 0.7f))
        ),
        topLeft = Offset(cx - 102f * scale, floorY - 48f * scale),
        size = Size(44f * scale, 45f * scale),
        cornerRadius = CornerRadius(10f * scale, 10f * scale)
    )
    drawFloorShadow(cx + 12f * scale, floorY, 64f * scale, scale)

    val shoulder = Offset(cx - 60f * scale, floorY - 52f * scale)
    val head = Offset(shoulder.x - 18f * scale, shoulder.y - 12f * scale)
    val hip = Offset(cx - 2f * scale, floorY - 22f * scale - phase * 40f * scale)
    val knee = Offset(cx + 58f * scale, floorY - 56f * scale)
    val ankle = Offset(cx + 66f * scale, floorY - 5f * scale)

    // Back leg slightly offset
    val bKnee = Offset(knee.x - 5f * scale, knee.y - 3f * scale)
    val bAnkle = Offset(ankle.x - 5f * scale, ankle.y)
    drawLimb3D(hip, bKnee, 14f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawLimb3D(bKnee, bAnkle, 11f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)

    drawTorsoAndWaist(hip, shoulder, scale)
    drawHeadAndWavyHair(head, 14.5f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)

    // Front leg + shoe
    drawLimb3D(hip, knee, 15.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(knee, ankle, 12f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(ankle, facingRight = true, scale = scale)

    // Barbell pad + plate
    val platePos = Offset(hip.x, hip.y - 9f * scale)
    drawCircle(
        brush = Brush.radialGradient(listOf(AvatarPalette.EquipmentSage, AvatarPalette.LeggingShadow)),
        radius = 12f * scale,
        center = platePos
    )
    drawCircle(color = AvatarPalette.ShoeCream, radius = 3.5f * scale, center = platePos)

    // Hand holding barbell steady
    drawLimb3D(shoulder, platePos, 9f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
}

private fun DrawScope.drawLunge3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    val drop = phase * 40f * scale
    val fAnkle = Offset(cx + 38f * scale, floorY - 5f * scale)
    val fKnee = Offset(cx + 42f * scale, floorY - 54f * scale + drop * 0.22f)
    val hip = Offset(cx, floorY - 102f * scale + drop)
    val bKnee = Offset(cx - 34f * scale, floorY - 52f * scale + drop * 0.85f)
    val bAnkle = Offset(cx - 60f * scale, floorY - 5f * scale)
    val shoulder = Offset(hip.x + 3f * scale, hip.y - 54f * scale)
    val head = Offset(shoulder.x + 2f * scale, shoulder.y - 20f * scale)

    drawFloorShadow(cx - 4f * scale, floorY, 56f * scale, scale)

    // Back leg & back arm
    drawLimb3D(hip, bKnee, 14f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawLimb3D(bKnee, bAnkle, 11f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawSneaker3D(bAnkle, facingRight = true, scale = scale, isBack = true)

    drawTorsoAndWaist(hip, shoulder, scale)
    drawHeadAndWavyHair(head, 15.5f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)

    // Front leg & arm holding dumbbell
    drawLimb3D(hip, fKnee, 15.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(fKnee, fAnkle, 12f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(fAnkle, facingRight = true, scale = scale)

    val hand = Offset(shoulder.x + 4f * scale, shoulder.y + 42f * scale)
    drawLimb3D(shoulder, hand, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawRoundRect(
        color = AvatarPalette.EquipmentSage,
        topLeft = Offset(hand.x - 10f * scale, hand.y - 4f * scale),
        size = Size(20f * scale, 8f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
}

private fun DrawScope.drawRdl3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    val ankle = Offset(cx - 6f * scale, floorY - 5f * scale)
    val knee = Offset(cx - 4f * scale, floorY - 54f * scale)
    val hip = Offset(cx - 8f * scale - phase * 22f * scale, floorY - 102f * scale + phase * 6f * scale)

    val angle = (1f - phase) * (PI.toFloat() / 2.15f) + phase * 0.22f
    val torsoLen = 60f * scale
    val shoulder = Offset(hip.x + cos(angle) * torsoLen, hip.y - sin(angle) * torsoLen)
    val head = Offset(shoulder.x + cos(angle) * 20f * scale, shoulder.y - sin(angle) * 20f * scale)
    val hand = Offset(shoulder.x + 4f * scale, shoulder.y + 44f * scale)

    drawFloorShadow(cx - phase * 6f * scale, floorY, 34f * scale, scale)

    // Back leg subtle depth
    drawLimb3D(hip, Offset(knee.x - 4f * scale, knee.y), 14f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawLimb3D(Offset(knee.x - 4f * scale, knee.y), Offset(ankle.x - 4f * scale, ankle.y), 11f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)

    drawTorsoAndWaist(hip, shoulder, scale)
    drawHeadAndWavyHair(head, 15.5f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)

    drawLimb3D(hip, knee, 15.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(knee, ankle, 12f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(ankle, facingRight = true, scale = scale)

    drawLimb3D(shoulder, hand, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawRoundRect(
        color = AvatarPalette.EquipmentSage,
        topLeft = Offset(hand.x - 12f * scale, hand.y - 5f * scale),
        size = Size(24f * scale, 10f * scale),
        cornerRadius = CornerRadius(5f * scale, 5f * scale)
    )
}

private fun DrawScope.drawKickback3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    drawFloorShadow(cx, floorY, 64f * scale, scale)

    val hand = Offset(cx + 38f * scale, floorY - 5f * scale)
    val shoulder = Offset(cx + 35f * scale, floorY - 56f * scale)
    val head = Offset(shoulder.x + 18f * scale, shoulder.y - 10f * scale)
    val hip = Offset(cx - 22f * scale, floorY - 58f * scale)
    val supportKnee = Offset(cx - 24f * scale, floorY - 6f * scale)
    val supportFoot = Offset(cx - 56f * scale, floorY - 5f * scale)

    val activeKnee = Offset(cx - 38f * scale - phase * 34f * scale, floorY - 32f * scale - phase * 48f * scale)
    val activeFoot = Offset(activeKnee.x - 14f * scale - phase * 22f * scale, activeKnee.y - 22f * scale - phase * 18f * scale)

    // Back support arm & leg
    drawLimb3D(hip, supportKnee, 13.5f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawLimb3D(supportKnee, supportFoot, 11f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawLimb3D(Offset(shoulder.x - 4f * scale, shoulder.y), Offset(hand.x - 4f * scale, hand.y), 8.5f * scale, AvatarPalette.SkinBack, AvatarPalette.SkinShadow, AvatarPalette.SkinShadow)

    drawTorsoAndWaist(hip, shoulder, scale)
    drawHeadAndWavyHair(head, 14.5f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)

    // Front support arm & kicking leg
    drawLimb3D(shoulder, hand, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawLimb3D(hip, activeKnee, 15f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(activeKnee, activeFoot, 12f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(activeFoot, facingRight = false, scale = scale)
}

private fun DrawScope.drawRow3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    drawFloorShadow(cx, floorY, 38f * scale, scale)

    val ankle = Offset(cx - 16f * scale, floorY - 5f * scale)
    val knee = Offset(cx - 10f * scale, floorY - 52f * scale)
    val hip = Offset(cx - 20f * scale, floorY - 98f * scale)
    val shoulder = Offset(cx + 32f * scale, floorY - 122f * scale)
    val head = Offset(shoulder.x + 18f * scale, shoulder.y - 9f * scale)

    val elbow = Offset(shoulder.x - phase * 22f * scale, shoulder.y + 28f * scale - phase * 18f * scale)
    val hand = Offset(elbow.x + 7f * scale, elbow.y + 26f * scale - phase * 8f * scale)

    drawLimb3D(hip, Offset(knee.x - 5f * scale, knee.y), 14f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawLimb3D(Offset(knee.x - 5f * scale, knee.y), Offset(ankle.x - 5f * scale, ankle.y), 11f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)

    drawTorsoAndWaist(hip, shoulder, scale)
    drawHeadAndWavyHair(head, 15f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)

    drawLimb3D(hip, knee, 15.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(knee, ankle, 12f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(ankle, facingRight = true, scale = scale)

    drawLimb3D(shoulder, elbow, 10f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawLimb3D(elbow, hand, 9f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawRoundRect(
        color = AvatarPalette.EquipmentSage,
        topLeft = Offset(hand.x - 10f * scale, hand.y - 4f * scale),
        size = Size(20f * scale, 8f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
}

private fun DrawScope.drawShoulderPress3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    drawFloorShadow(cx, floorY, 34f * scale, scale)

    val lAnkle = Offset(cx - 13f * scale, floorY - 5f * scale)
    val rAnkle = Offset(cx + 13f * scale, floorY - 5f * scale)
    val lKnee = Offset(cx - 12f * scale, floorY - 40f * scale)
    val rKnee = Offset(cx + 12f * scale, floorY - 40f * scale)
    val hip = Offset(cx, floorY - 76f * scale)
    val shoulder = Offset(cx, floorY - 126f * scale)
    val head = Offset(cx, shoulder.y - 22f * scale)

    drawLimb3D(Offset(cx - 8f * scale, hip.y), lKnee, 14f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(lKnee, lAnkle, 11.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(lAnkle, facingRight = false, scale = scale)

    drawLimb3D(Offset(cx + 8f * scale, hip.y), rKnee, 14f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(rKnee, rAnkle, 11.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(rAnkle, facingRight = true, scale = scale)

    drawTorsoAndWaist(hip, shoulder, scale, widthMultiplier = 1.15f)
    drawHeadAndWavyHair(head, 16f * scale, hairLag, blinkOpen, facingRight = true, frontFacing = true, scale = scale)

    val elbowX = 28f * scale - phase * 8f * scale
    val elbowY = shoulder.y + 6f * scale - phase * 28f * scale
    val handX = 32f * scale - phase * 11f * scale
    val handY = shoulder.y - 14f * scale - phase * 48f * scale

    listOf(-1f, 1f).forEach { side ->
        val sh = Offset(cx + side * 12f * scale, shoulder.y + 2f * scale)
        val el = Offset(cx + side * elbowX, elbowY)
        val ha = Offset(cx + side * handX, handY)
        drawLimb3D(sh, el, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
        drawLimb3D(el, ha, 8.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
        drawRoundRect(
            color = AvatarPalette.EquipmentSage,
            topLeft = Offset(ha.x - 9f * scale, ha.y - 4f * scale),
            size = Size(18f * scale, 8f * scale),
            cornerRadius = CornerRadius(4f * scale, 4f * scale)
        )
    }
}

private fun DrawScope.drawPushUp3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(AvatarPalette.EquipmentWood, AvatarPalette.EquipmentWood.copy(alpha = 0.7f))
        ),
        topLeft = Offset(cx + 42f * scale, floorY - 40f * scale),
        size = Size(48f * scale, 38f * scale),
        cornerRadius = CornerRadius(10f * scale, 10f * scale)
    )
    drawFloorShadow(cx - 12f * scale, floorY, 64f * scale, scale)

    val feet = Offset(cx - 78f * scale, floorY - 5f * scale)
    val hand = Offset(cx + 58f * scale, floorY - 42f * scale)
    val drop = phase * 24f * scale
    val shoulder = Offset(cx + 44f * scale + phase * 5f * scale, floorY - 78f * scale + drop)
    val hip = Offset(cx - 18f * scale, floorY - 44f * scale + drop * 0.5f)
    val head = Offset(shoulder.x + 18f * scale, shoulder.y - 10f * scale)
    val elbow = Offset(shoulder.x - 14f * scale, (shoulder.y + hand.y) * 0.5f + 5f * scale)

    // Back arm
    drawLimb3D(Offset(shoulder.x - 3f * scale, shoulder.y), Offset(hand.x - 3f * scale, hand.y), 8.5f * scale, AvatarPalette.SkinBack, AvatarPalette.SkinShadow, AvatarPalette.SkinShadow)

    drawLimb3D(hip, feet, 13.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(feet, facingRight = true, scale = scale)
    drawTorsoAndWaist(hip, shoulder, scale)
    drawHeadAndWavyHair(head, 14f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)

    // Front arm
    drawLimb3D(shoulder, elbow, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawLimb3D(elbow, hand, 8.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
}

private fun DrawScope.drawPlank3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    drawFloorShadow(cx, floorY, 72f * scale, scale)

    val breatheLift = phase * 4.5f * scale
    val toes = Offset(cx - 78f * scale, floorY - 5f * scale)
    val hip = Offset(cx - 14f * scale, floorY - 44f * scale - breatheLift)
    val shoulder = Offset(cx + 48f * scale, floorY - 46f * scale - breatheLift)
    val elbow = Offset(cx + 50f * scale, floorY - 7f * scale)
    val forearm = Offset(cx + 72f * scale, floorY - 7f * scale)
    val head = Offset(shoulder.x + 20f * scale, shoulder.y - 6f * scale)

    // Subtle core breathing aura
    drawCircle(
        color = AvatarPalette.LeggingHighlight.copy(alpha = 0.16f + phase * 0.14f),
        radius = (22f + phase * 6f) * scale,
        center = hip
    )

    drawLimb3D(hip, toes, 13.5f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawSneaker3D(toes, facingRight = true, scale = scale)
    drawTorsoAndWaist(hip, shoulder, scale)
    drawHeadAndWavyHair(head, 14f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)

    drawLimb3D(shoulder, elbow, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
    drawLimb3D(elbow, forearm, 8.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)
}

private fun DrawScope.drawCatCow3D(
    phase: Float,
    hairLag: Float,
    blinkOpen: Boolean,
    floorY: Float,
    scale: Float
) {
    val cx = size.width * 0.5f
    drawFloorShadow(cx, floorY, 64f * scale, scale)

    val knee = Offset(cx - 46f * scale, floorY - 6f * scale)
    val foot = Offset(cx - 78f * scale, floorY - 5f * scale)
    val hand = Offset(cx + 46f * scale, floorY - 5f * scale)
    val hip = Offset(cx - 44f * scale, floorY - 58f * scale)
    val shoulder = Offset(cx + 44f * scale, floorY - 58f * scale)

    val archOffset = (phase - 0.5f) * 44f * scale
    val spineMid = Offset(cx, floorY - 58f * scale - archOffset)
    val head = Offset(shoulder.x + 20f * scale, shoulder.y - 12f * scale + archOffset * 0.35f)

    // Back leg & arm
    drawLimb3D(hip, Offset(knee.x - 4f * scale, knee.y), 12.5f * scale, AvatarPalette.LeggingBack, AvatarPalette.LeggingShadow, AvatarPalette.LeggingShadow)
    drawLimb3D(Offset(shoulder.x - 4f * scale, shoulder.y), Offset(hand.x - 4f * scale, hand.y), 8.5f * scale, AvatarPalette.SkinBack, AvatarPalette.SkinShadow, AvatarPalette.SkinShadow)

    // Curved spine in Sage + Terracotta
    val hipToMid = Offset((hip.x + spineMid.x) * 0.5f, (hip.y + spineMid.y) * 0.5f)
    drawLimb3D(hip, hipToMid, 20f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(hipToMid, shoulder, 20f * scale, AvatarPalette.TopHighlight, AvatarPalette.TopMid, AvatarPalette.TopShadow)

    // Front leg & arm
    drawLimb3D(hip, knee, 14f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(knee, foot, 11f * scale, AvatarPalette.LeggingHighlight, AvatarPalette.LeggingMid, AvatarPalette.LeggingShadow)
    drawLimb3D(shoulder, hand, 9.5f * scale, AvatarPalette.SkinHighlight, AvatarPalette.SkinMid, AvatarPalette.SkinShadow)

    drawHeadAndWavyHair(head, 14.5f * scale, hairLag, blinkOpen, facingRight = true, scale = scale)
}
