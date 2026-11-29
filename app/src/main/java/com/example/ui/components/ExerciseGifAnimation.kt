package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.ExerciseAnimationType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt

private data class FrameBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}

private data class LoadedSpriteSheet(
    val image: ImageBitmap,
    val frames: List<FrameBounds>,
    val maxFrameWidth: Int,
    val maxFrameHeight: Int
)

private data class SpriteSheetSpec(
    val assetName: String,
    val columns: Int,
    val rows: Int,
    val frameDelayMs: Long,
    val sequence: IntArray,
    val customFrames: List<FrameBounds> = emptyList()
)

/**
 * Layouts and curated sequences mapped directly to each bundled sprite sheet.
 *
 * - Regular 4x1 sheets: Squat, Hip Thrust, Lunge, RDL, Row, Shoulder Press
 * - Regular 4x2 sheets: Glute Kickback, Plank (WA1137), Cat-Cow (WA7896)
 * - Irregular 5-pose sheet: Push-Up (WA3237) using measured source rectangles
 */
private fun ExerciseAnimationType.spriteSpec(): SpriteSheetSpec = when (this) {
    ExerciseAnimationType.SQUAT -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA2216.jpg",
        columns = 4,
        rows = 1,
        frameDelayMs = 480L,
        sequence = intArrayOf(0, 1, 2, 2, 1, 0)
    )
    ExerciseAnimationType.HIP_THRUST -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA6255.jpg",
        columns = 4,
        rows = 1,
        frameDelayMs = 480L,
        sequence = intArrayOf(0, 1, 2, 2, 1, 0)
    )
    ExerciseAnimationType.LUNGE -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA0139.jpg",
        columns = 4,
        rows = 1,
        frameDelayMs = 480L,
        sequence = intArrayOf(0, 1, 2, 2, 1, 0)
    )
    ExerciseAnimationType.ROMANIAN_DEADLIFT -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA0490.jpg",
        columns = 4,
        rows = 1,
        frameDelayMs = 480L,
        sequence = intArrayOf(0, 1, 2, 2, 1, 0)
    )
    ExerciseAnimationType.GLUTE_KICKBACK -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA3721.jpg",
        columns = 4,
        rows = 2,
        frameDelayMs = 460L,
        sequence = intArrayOf(0, 1, 2, 2, 1, 0)
    )
    ExerciseAnimationType.ROW -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA3141.jpg",
        columns = 4,
        rows = 1,
        frameDelayMs = 540L,
        // Frame 1 on this sheet is skipped so only anatomical bent-over row frames play
        sequence = intArrayOf(0, 2, 2, 0)
    )
    ExerciseAnimationType.SHOULDER_PRESS -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA4495.jpg",
        columns = 4,
        rows = 1,
        frameDelayMs = 480L,
        sequence = intArrayOf(0, 1, 2, 2, 1, 0)
    )
    ExerciseAnimationType.PUSH_UP -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA3237.jpg",
        columns = 1,
        rows = 1,
        frameDelayMs = 420L,
        sequence = intArrayOf(0, 1, 2, 3, 4, 4, 3, 2, 1, 0),
        customFrames = listOf(
            FrameBounds(1692, 544, 2238, 978),
            FrameBounds(1674, 200, 2240, 552),
            FrameBounds(4, 274, 608, 618),
            FrameBounds(498, 594, 1090, 970),
            FrameBounds(1110, 632, 1690, 978)
        )
    )
    ExerciseAnimationType.PLANK -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA1137.jpg",
        columns = 4,
        rows = 2,
        frameDelayMs = 620L,
        sequence = intArrayOf(0, 1, 1, 0)
    )
    ExerciseAnimationType.CAT_COW -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA7896.jpg",
        columns = 4,
        rows = 2,
        frameDelayMs = 480L,
        sequence = intArrayOf(0, 2, 1, 1, 2, 0)
    )
}

private fun SpriteSheetSpec.rawFrameBounds(bitmapWidth: Int, bitmapHeight: Int): List<FrameBounds> {
    if (customFrames.isNotEmpty()) {
        return customFrames.map { frame ->
            FrameBounds(
                left = (frame.left / 2240f * bitmapWidth).roundToInt().coerceIn(0, bitmapWidth - 1),
                top = (frame.top / 1120f * bitmapHeight).roundToInt().coerceIn(0, bitmapHeight - 1),
                right = (frame.right / 2240f * bitmapWidth).roundToInt().coerceIn(1, bitmapWidth),
                bottom = (frame.bottom / 1120f * bitmapHeight).roundToInt().coerceIn(1, bitmapHeight)
            )
        }
    }

    val cellWidth = bitmapWidth / columns
    val cellHeight = bitmapHeight / rows
    return buildList(columns * rows) {
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                val left = column * cellWidth
                val top = row * cellHeight
                add(
                    FrameBounds(
                        left = left,
                        top = top,
                        right = if (column == columns - 1) bitmapWidth else left + cellWidth,
                        bottom = if (row == rows - 1) bitmapHeight else top + cellHeight
                    )
                )
            }
        }
    }
}

private fun decodeMutableArgbBitmap(context: Context, assetName: String): Bitmap {
    val options = BitmapFactory.Options().apply {
        inMutable = true
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    val decoded = context.assets.open("exercises/$assetName").use { input ->
        BitmapFactory.decodeStream(input, null, options)
    } ?: error("Não foi possível decodificar $assetName")

    val mutable = if (decoded.isMutable && decoded.config == Bitmap.Config.ARGB_8888) {
        decoded
    } else {
        decoded.copy(Bitmap.Config.ARGB_8888, true).also {
            if (decoded != it) decoded.recycle()
        }
    }
    mutable.setHasAlpha(true)
    return mutable
}

private fun loadExerciseSpriteSheet(
    context: Context,
    spec: SpriteSheetSpec
): LoadedSpriteSheet {
    val bitmap = decodeMutableArgbBitmap(context, spec.assetName)
    val width = bitmap.width
    val height = bitmap.height
    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    removeEdgeConnectedBlack(pixels, width, height)
    bitmap.setPixels(pixels, 0, width, 0, 0, width, height)

    val trimmedFrames = spec.rawFrameBounds(width, height).map { bounds ->
        trimToOpaqueContent(pixels, width, bounds)
    }
    val maxW = trimmedFrames.maxOfOrNull { it.width }?.coerceAtLeast(1) ?: width
    val maxH = trimmedFrames.maxOfOrNull { it.height }?.coerceAtLeast(1) ?: height

    return LoadedSpriteSheet(
        image = bitmap.asImageBitmap(),
        frames = trimmedFrames,
        maxFrameWidth = maxW,
        maxFrameHeight = maxH
    )
}

private fun loadWelcomeSpriteSheet(context: Context): LoadedSpriteSheet {
    val bitmap = decodeMutableArgbBitmap(context, "file_00000000f240820ea5481b6300452e5d.png")
    val width = bitmap.width
    val height = bitmap.height
    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    val cellWidth = width / 3
    val cellHeight = height / 3
    val rawCells = buildList(9) {
        for (row in 0 until 3) {
            for (column in 0 until 3) {
                val left = column * cellWidth
                val top = row * cellHeight
                add(
                    FrameBounds(
                        left = left,
                        top = top,
                        right = if (column == 2) width else left + cellWidth,
                        bottom = if (row == 2) height else top + cellHeight
                    )
                )
            }
        }
    }
    val trimmed = rawCells.map { bounds -> trimToOpaqueContent(pixels, width, bounds) }
    val maxW = trimmed.maxOfOrNull { it.width }?.coerceAtLeast(1) ?: cellWidth
    val maxH = trimmed.maxOfOrNull { it.height }?.coerceAtLeast(1) ?: cellHeight

    return LoadedSpriteSheet(
        image = bitmap.asImageBitmap(),
        frames = trimmed,
        maxFrameWidth = maxW,
        maxFrameHeight = maxH
    )
}

/**
 * Flood-fills edge-connected dark studio pixels to transparent while softly
 * feathering boundary pixels so dark leggings and curls keep clean silhouettes.
 */
private fun removeEdgeConnectedBlack(pixels: IntArray, width: Int, height: Int) {
    val visited = BooleanArray(pixels.size)
    val queue = IntArray(pixels.size)
    var head = 0
    var tail = 0

    fun processIfDark(index: Int) {
        if (visited[index]) return
        val pixel = pixels[index]
        val alpha = pixel ushr 24
        if (alpha == 0) {
            visited[index] = true
            return
        }

        val red = (pixel shr 16) and 0xFF
        val green = (pixel shr 8) and 0xFF
        val blue = pixel and 0xFF
        val maxChannel = maxOf(red, green, blue)

        if (maxChannel <= 28) {
            visited[index] = true
            pixels[index] = pixel and 0x00FFFFFF
            queue[tail++] = index
        } else if (maxChannel <= 46) {
            visited[index] = true
            val softAlpha = (((maxChannel - 28) * 255) / 18).coerceIn(0, 255)
            pixels[index] = (softAlpha shl 24) or (pixel and 0x00FFFFFF)
        }
    }

    for (x in 0 until width) {
        processIfDark(x)
        processIfDark((height - 1) * width + x)
    }
    for (y in 1 until height - 1) {
        processIfDark(y * width)
        processIfDark(y * width + width - 1)
    }

    while (head < tail) {
        val index = queue[head++]
        val x = index % width
        val y = index / width
        if (x > 0) processIfDark(index - 1)
        if (x < width - 1) processIfDark(index + 1)
        if (y > 0) processIfDark(index - width)
        if (y < height - 1) processIfDark(index + width)
    }
}

private fun trimToOpaqueContent(
    pixels: IntArray,
    bitmapWidth: Int,
    bounds: FrameBounds
): FrameBounds {
    var minX = bounds.right
    var maxX = bounds.left
    var minY = bounds.bottom
    var maxY = bounds.top

    for (y in bounds.top until bounds.bottom) {
        val rowOffset = y * bitmapWidth
        for (x in bounds.left until bounds.right) {
            val alpha = (pixels[rowOffset + x] ushr 24) and 0xFF
            if (alpha > 24) {
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
            }
        }
    }

    if (minX > maxX || minY > maxY) return bounds
    return FrameBounds(
        left = (minX - 4).coerceAtLeast(bounds.left),
        top = (minY - 4).coerceAtLeast(bounds.top),
        right = (maxX + 5).coerceAtMost(bounds.right),
        bottom = (maxY + 4).coerceAtMost(bounds.bottom)
    )
}

/**
 * Draws a frame using a uniform sheet scale and consistent bottom alignment
 * so the avatar stays grounded without jumping or resizing across poses.
 */
private fun DrawScope.drawGroundedFrame(
    sheet: LoadedSpriteSheet,
    bounds: FrameBounds,
    alpha: Float,
    safeScale: Float,
    baselineFraction: Float
) {
    if (alpha <= 0.01f) return

    val uniformScale = min(
        size.width / sheet.maxFrameWidth.toFloat(),
        size.height / sheet.maxFrameHeight.toFloat()
    ) * safeScale

    val srcWidth = bounds.width.coerceAtLeast(1)
    val srcHeight = bounds.height.coerceAtLeast(1)
    val dstWidth = (srcWidth * uniformScale).roundToInt().coerceAtLeast(1)
    val dstHeight = (srcHeight * uniformScale).roundToInt().coerceAtLeast(1)
    val dstLeft = ((size.width - dstWidth) * 0.5f).roundToInt()
    val dstTop = (size.height * baselineFraction - dstHeight).roundToInt().coerceAtLeast(0)

    drawImage(
        image = sheet.image,
        srcOffset = IntOffset(bounds.left, bounds.top),
        srcSize = IntSize(srcWidth, srcHeight),
        dstOffset = IntOffset(dstLeft, dstTop),
        dstSize = IntSize(dstWidth, dstHeight),
        alpha = alpha.coerceIn(0f, 1f)
    )
}

@Composable
fun ExerciseGifAnimation(
    animationType: ExerciseAnimationType,
    inhaleCue: String,
    exhaleCue: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = remember(animationType) { animationType.spriteSpec() }
    val frameSequence = spec.sequence
    val spriteSheet by produceState<LoadedSpriteSheet?>(initialValue = null, animationType) {
        value = withContext(Dispatchers.IO) {
            runCatching { loadExerciseSpriteSheet(context, spec) }.getOrNull()
        }
    }

    var isPlaying by remember(animationType) { mutableStateOf(true) }
    var currentStep by remember(animationType) { mutableIntStateOf(0) }
    var previousStep by remember(animationType) { mutableIntStateOf(0) }
    var isInhalePhase by remember(animationType) { mutableStateOf(true) }
    val crossfadeProgress = remember(animationType) { Animatable(1f) }

    LaunchedEffect(isPlaying, spriteSheet, animationType) {
        if (isPlaying && spriteSheet != null) {
            while (true) {
                delay(spec.frameDelayMs)
                previousStep = currentStep
                val nextStep = (currentStep + 1) % frameSequence.size
                currentStep = nextStep
                isInhalePhase = nextStep < (frameSequence.size + 1) / 2
                crossfadeProgress.snapTo(0f)
                crossfadeProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
                )
            }
        } else {
            crossfadeProgress.snapTo(1f)
        }
    }

    val currentFrame = spriteSheet?.frames?.getOrNull(frameSequence.getOrElse(currentStep) { 0 })
    val prevFrame = spriteSheet?.frames?.getOrNull(frameSequence.getOrElse(previousStep) { 0 })
    val shadowColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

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
                    .height(270.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceContainerLowest,
                                MaterialTheme.colorScheme.surfaceContainer
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (spriteSheet == null) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sheet = spriteSheet ?: return@Canvas
                        val baselineY = size.height * 0.93f
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(shadowColor, Color.Transparent),
                                center = Offset(size.width * 0.5f, baselineY),
                                radius = size.width * 0.30f
                            ),
                            topLeft = Offset(size.width * 0.22f, baselineY - 10f),
                            size = Size(size.width * 0.56f, 20f)
                        )

                        val blend = crossfadeProgress.value
                        if (prevFrame != null && prevFrame != currentFrame && blend < 1f) {
                            drawGroundedFrame(
                                sheet = sheet,
                                bounds = prevFrame,
                                alpha = 1f - blend,
                                safeScale = 0.88f,
                                baselineFraction = 0.93f
                            )
                        }
                        if (currentFrame != null) {
                            drawGroundedFrame(
                                sheet = sheet,
                                bounds = currentFrame,
                                alpha = if (prevFrame != currentFrame) blend else 1f,
                                safeScale = 0.88f,
                                baselineFraction = 0.93f
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isInhalePhase) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.94f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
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
                            .size(48.dp)
                            .testTag("toggle_exercise_animation_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar animacao" else "Reproduzir animacao"
                        )
                    }
                }
            }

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

/** Smooth 9-frame waving avatar animation rendered directly from the transparent sprite sheet. */
@Composable
fun WelcomeSpriteAnimation(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val spriteSheet by produceState<LoadedSpriteSheet?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            runCatching { loadWelcomeSpriteSheet(context) }.getOrNull()
        }
    }

    var currentFrameIndex by remember { mutableIntStateOf(0) }
    var previousFrameIndex by remember { mutableIntStateOf(0) }
    val crossfadeProgress = remember { Animatable(1f) }

    LaunchedEffect(spriteSheet) {
        if (spriteSheet != null) {
            while (true) {
                delay(340L)
                previousFrameIndex = currentFrameIndex
                currentFrameIndex = (currentFrameIndex + 1) % 9
                crossfadeProgress.snapTo(0f)
                crossfadeProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    Canvas(modifier = modifier) {
        val sheet = spriteSheet ?: return@Canvas
        val prevBounds = sheet.frames.getOrNull(previousFrameIndex)
        val currBounds = sheet.frames.getOrNull(currentFrameIndex)
        val blend = crossfadeProgress.value

        if (prevBounds != null && prevBounds != currBounds && blend < 1f) {
            drawGroundedFrame(
                sheet = sheet,
                bounds = prevBounds,
                alpha = 1f - blend,
                safeScale = 0.96f,
                baselineFraction = 1.0f
            )
        }
        if (currBounds != null) {
            drawGroundedFrame(
                sheet = sheet,
                bounds = currBounds,
                alpha = if (prevBounds != currBounds) blend else 1f,
                safeScale = 0.96f,
                baselineFraction = 1.0f
            )
        }
    }
}

/** Displays the supplied multi-exercise pose sheet as a static visual guide. */
@Composable
fun ExerciseSpriteCatalogPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val referenceSheet by produceState<ImageBitmap?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                decodeMutableArgbBitmap(context, "file_000000000480820ebe405528e842ac13.png")
                    .asImageBitmap()
            }.getOrNull()
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Guia visual dos exercicios",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Referencia ilustrada das posicoes. Na ficha individual, acompanhe a sequencia completa de cada movimento.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            referenceSheet?.let { bitmap ->
                Image(
                    bitmap = bitmap,
                    contentDescription = "Folha original com poses dos exercicios do GioFit",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            }
        }
    }
}
