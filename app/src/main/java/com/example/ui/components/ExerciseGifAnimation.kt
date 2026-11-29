package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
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

private data class SpriteSheetSpec(
    val assetName: String,
    val columns: Int,
    val rows: Int,
    val frameDelayMs: Long,
    val customFrames: List<FrameBounds> = emptyList()
) {
    val frameCount: Int get() = if (customFrames.isNotEmpty()) customFrames.size else columns * rows
}

/**
 * Layouts are defined from the supplied original sprite sheets.
 *
 * Most exercise sheets are 4x1. Kickback, plank and cat-cow are 4x2.
 * Push-up is an irregular five-pose composition and therefore uses explicit
 * source rectangles instead of pretending that it is a regular 4x2 grid.
 */
private fun ExerciseAnimationType.spriteSpec(): SpriteSheetSpec = when (this) {
    ExerciseAnimationType.SQUAT -> SpriteSheetSpec("IMG-20261129-WA2216.jpg", 4, 1, 700L)
    ExerciseAnimationType.HIP_THRUST -> SpriteSheetSpec("IMG-20261129-WA6255.jpg", 4, 1, 700L)
    ExerciseAnimationType.LUNGE -> SpriteSheetSpec("IMG-20261129-WA0139.jpg", 4, 1, 700L)
    ExerciseAnimationType.ROMANIAN_DEADLIFT -> SpriteSheetSpec("IMG-20261129-WA0490.jpg", 4, 1, 700L)
    ExerciseAnimationType.GLUTE_KICKBACK -> SpriteSheetSpec("IMG-20261129-WA3721.jpg", 4, 2, 500L)
    ExerciseAnimationType.ROW -> SpriteSheetSpec("IMG-20261129-WA3141.jpg", 4, 1, 700L)
    ExerciseAnimationType.SHOULDER_PRESS -> SpriteSheetSpec("IMG-20261129-WA4495.jpg", 4, 1, 700L)
    ExerciseAnimationType.PUSH_UP -> SpriteSheetSpec(
        assetName = "IMG-20261129-WA1137.jpg",
        columns = 1,
        rows = 1,
        frameDelayMs = 600L,
        customFrames = listOf(
            FrameBounds(0, 260, 620, 630),
            FrameBounds(1665, 190, 2240, 565),
            FrameBounds(485, 580, 1105, 985),
            FrameBounds(1097, 615, 1704, 995),
            FrameBounds(1678, 530, 2240, 995)
        )
    )
    ExerciseAnimationType.PLANK -> SpriteSheetSpec("IMG-20261129-WA3237.jpg", 4, 2, 500L)
    ExerciseAnimationType.CAT_COW -> SpriteSheetSpec("IMG-20261129-WA7896.jpg", 4, 2, 500L)
}

private fun SpriteSheetSpec.frameSequence(): IntArray = when (frameCount) {
    4 -> intArrayOf(0, 1, 2, 3, 3, 2, 1, 0)
    5 -> intArrayOf(0, 1, 2, 3, 4, 4, 3, 2, 1, 0)
    8 -> intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 7, 6, 5, 4, 3, 2, 1, 0)
    else -> IntArray(frameCount) { it }
}

private fun SpriteSheetSpec.frameBounds(bitmapWidth: Int, bitmapHeight: Int): List<FrameBounds> {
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
    return buildList(frameCount) {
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

/**
 * Keeps the source resolution intact. JPEG sheets have their edge-connected
 * black studio background made transparent without removing dark clothing.
 */
private fun loadSpriteSheet(
    context: Context,
    assetName: String,
    removeBlackBackground: Boolean
): ImageBitmap {
    val bitmap = context.assets.open("exercises/$assetName").use { input ->
        BitmapFactory.decodeStream(input)
    } ?: error("Não foi possível decodificar $assetName")

    if (removeBlackBackground) {
        removeEdgeConnectedBlack(bitmap)
    }
    return bitmap.asImageBitmap()
}

private fun removeEdgeConnectedBlack(bitmap: Bitmap) {
    val width = bitmap.width
    val height = bitmap.height
    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    val queue = IntArray(pixels.size)
    var head = 0
    var tail = 0

    fun enqueueIfBackground(index: Int) {
        val pixel = pixels[index]
        if ((pixel ushr 24) == 0) return

        val red = (pixel shr 16) and 0xFF
        val green = (pixel shr 8) and 0xFF
        val blue = pixel and 0xFF
        if (maxOf(red, green, blue) <= 38) {
            pixels[index] = pixel and 0x00FFFFFF
            queue[tail++] = index
        }
    }

    for (x in 0 until width) {
        enqueueIfBackground(x)
        enqueueIfBackground((height - 1) * width + x)
    }
    for (y in 1 until height - 1) {
        enqueueIfBackground(y * width)
        enqueueIfBackground(y * width + width - 1)
    }

    while (head < tail) {
        val index = queue[head++]
        val x = index % width
        val y = index / width
        if (x > 0) enqueueIfBackground(index - 1)
        if (x < width - 1) enqueueIfBackground(index + 1)
        if (y > 0) enqueueIfBackground(index - width)
        if (y < height - 1) enqueueIfBackground(index + width)
    }

    bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
}

/** Fits a complete source frame inside the destination, with a small safe margin. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFittedFrame(
    bitmap: ImageBitmap,
    bounds: FrameBounds,
    safeScale: Float = 0.94f
) {
    val sourceWidth = bounds.width.coerceAtLeast(1)
    val sourceHeight = bounds.height.coerceAtLeast(1)
    val scale = min(
        size.width / sourceWidth.toFloat(),
        size.height / sourceHeight.toFloat()
    ) * safeScale

    val destinationWidth = (sourceWidth * scale).roundToInt().coerceAtLeast(1)
    val destinationHeight = (sourceHeight * scale).roundToInt().coerceAtLeast(1)
    drawImage(
        image = bitmap,
        srcOffset = IntOffset(bounds.left, bounds.top),
        srcSize = IntSize(sourceWidth, sourceHeight),
        dstOffset = IntOffset(
            ((size.width - destinationWidth) / 2f).roundToInt(),
            ((size.height - destinationHeight) / 2f).roundToInt()
        ),
        dstSize = IntSize(destinationWidth, destinationHeight)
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
    val frameSequence = remember(spec) { spec.frameSequence() }
    val spriteSheet by produceState<ImageBitmap?>(initialValue = null, spec.assetName) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                loadSpriteSheet(context, spec.assetName, removeBlackBackground = true)
            }.getOrNull()
        }
    }
    val frameBounds = remember(spriteSheet, spec) {
        spriteSheet?.let { spec.frameBounds(it.width, it.height) }.orEmpty()
    }

    var isPlaying by remember(animationType) { mutableStateOf(true) }
    var animationStep by remember(animationType) { mutableIntStateOf(0) }
    var isInhalePhase by remember(animationType) { mutableStateOf(true) }

    LaunchedEffect(isPlaying, spriteSheet, animationType) {
        if (isPlaying && spriteSheet != null) {
            while (true) {
                delay(spec.frameDelayMs)
                animationStep = (animationStep + 1) % frameSequence.size
                isInhalePhase = animationStep < frameSequence.size / 2
            }
        }
    }

    val frameIndex = frameSequence.getOrElse(animationStep) { 0 }
    val currentFrame = frameBounds.getOrNull(frameIndex)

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
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bitmap = spriteSheet
                    val bounds = currentFrame
                    if (bitmap != null && bounds != null) {
                        drawFittedFrame(bitmap, bounds)
                    }
                }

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
                            .size(40.dp)
                            .testTag("toggle_exercise_animation_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar animação" else "Reproduzir animação"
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
                    text = if (isInhalePhase) "Respiração: $inhaleCue" else "Respiração: $exhaleCue",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/** Original nine-frame welcome animation; no procedural avatar drawing is used. */
@Composable
fun WelcomeSpriteAnimation(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val spriteSheet by produceState<ImageBitmap?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                loadSpriteSheet(
                    context = context,
                    assetName = "file_00000000f240820ea5481b6300452e5d.png",
                    removeBlackBackground = false
                )
            }.getOrNull()
        }
    }

    var frameIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(spriteSheet) {
        if (spriteSheet != null) {
            while (true) {
                delay(420L)
                frameIndex = (frameIndex + 1) % 9
            }
        }
    }

    Canvas(modifier = modifier) {
        val bitmap = spriteSheet
        if (bitmap != null) {
            val frameWidth = bitmap.width / 3
            val frameHeight = bitmap.height / 3
            val column = frameIndex % 3
            val row = frameIndex / 3
            drawFittedFrame(
                bitmap = bitmap,
                bounds = FrameBounds(
                    left = column * frameWidth,
                    top = row * frameHeight,
                    right = if (column == 2) bitmap.width else (column + 1) * frameWidth,
                    bottom = if (row == 2) bitmap.height else (row + 1) * frameHeight
                ),
                safeScale = 0.96f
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
                loadSpriteSheet(
                    context = context,
                    assetName = "file_000000000480820ebe405528e842ac13.png",
                    removeBlackBackground = false
                )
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
                text = "Guia visual dos exercícios",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Referência ilustrada das posições. Na ficha individual, acompanhe a sequência completa de cada movimento.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            referenceSheet?.let { bitmap ->
                Image(
                    bitmap = bitmap,
                    contentDescription = "Folha original com poses dos exercícios do GioFit",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            }
        }
    }
}
