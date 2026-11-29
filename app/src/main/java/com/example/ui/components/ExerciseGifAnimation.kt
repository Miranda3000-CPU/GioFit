package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.withTransform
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

private const val SPRITE_COLUMNS = 4
private const val SPRITE_ROWS = 2
private const val FRAME_COUNT = SPRITE_COLUMNS * SPRITE_ROWS
private const val FRAME_DELAY_MS = 150L
private val FRAME_SEQUENCE = intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 6, 5, 4, 3, 2, 1)

private fun ExerciseAnimationType.spriteAsset(): String = when (this) {
    ExerciseAnimationType.SQUAT -> "IMG-20261129-WA2216.jpg"
    ExerciseAnimationType.HIP_THRUST -> "IMG-20261129-WA6255.jpg"
    ExerciseAnimationType.LUNGE -> "IMG-20261129-WA0139.jpg"
    ExerciseAnimationType.ROMANIAN_DEADLIFT -> "IMG-20261129-WA0490.jpg"
    ExerciseAnimationType.GLUTE_KICKBACK -> "IMG-20261129-WA3721.jpg"
    ExerciseAnimationType.ROW -> "IMG-20261129-WA3141.jpg"
    ExerciseAnimationType.SHOULDER_PRESS -> "IMG-20261129-WA4495.jpg"
    ExerciseAnimationType.PUSH_UP -> "IMG-20261129-WA1137.jpg"
    ExerciseAnimationType.PLANK -> "IMG-20261129-WA3237.jpg"
    ExerciseAnimationType.CAT_COW -> "IMG-20261129-WA7896.jpg"
}

/**
 * Loads a 4x2 JPEG sprite sheet and removes only the black background connected
 * to the image edges. Flood filling avoids removing isolated dark clothing.
 */
private fun loadExerciseSprite(context: android.content.Context, assetName: String): ImageBitmap {
    val decoded = context.assets.open("exercises/$assetName").use(BitmapFactory::decodeStream)
        ?: error("Não foi possível decodificar $assetName")

    val scaled = Bitmap.createScaledBitmap(decoded, 1120, 560, true)
    if (scaled !== decoded) decoded.recycle()

    val width = scaled.width
    val height = scaled.height
    val pixels = IntArray(width * height)
    scaled.getPixels(pixels, 0, width, 0, 0, width, height)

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

    scaled.setPixels(pixels, 0, width, 0, 0, width, height)
    return scaled.asImageBitmap()
}

@Composable
fun ExerciseGifAnimation(
    animationType: ExerciseAnimationType,
    inhaleCue: String,
    exhaleCue: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val assetName = remember(animationType) { animationType.spriteAsset() }
    val spriteSheet by produceState<ImageBitmap?>(initialValue = null, assetName) {
        value = withContext(Dispatchers.IO) {
            runCatching { loadExerciseSprite(context, assetName) }.getOrNull()
        }
    }

    var isPlaying by remember(animationType) { mutableStateOf(true) }
    var frameIndex by remember(animationType) { mutableStateOf(0) }
    var isInhalePhase by remember(animationType) { mutableStateOf(true) }

    LaunchedEffect(isPlaying, spriteSheet, animationType) {
        if (isPlaying && spriteSheet != null) {
            while (true) {
                delay(FRAME_DELAY_MS)
                val currentPosition = FRAME_SEQUENCE.indexOf(frameIndex).coerceAtLeast(0)
                frameIndex = FRAME_SEQUENCE[(currentPosition + 1) % FRAME_SEQUENCE.size]
                isInhalePhase = frameIndex < FRAME_COUNT / 2
            }
        }
    }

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
                    .height(225.dp)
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
                    if (bitmap != null) {
                        val frameWidth = bitmap.width / SPRITE_COLUMNS
                        val frameHeight = bitmap.height / SPRITE_ROWS
                        val column = frameIndex % SPRITE_COLUMNS
                        val row = frameIndex / SPRITE_COLUMNS
                        val scale = min(
                            size.width / frameWidth.toFloat(),
                            size.height / frameHeight.toFloat()
                        )
                        val destinationWidth = (frameWidth * scale).toInt()
                        val destinationHeight = (frameHeight * scale).toInt()
                        val destinationOffset = IntOffset(
                            ((size.width - destinationWidth) / 2f).toInt(),
                            ((size.height - destinationHeight) / 2f).toInt()
                        )
                        drawImage(
                            image = bitmap,
                            srcOffset = IntOffset(column * frameWidth, row * frameHeight),
                            srcSize = IntSize(frameWidth, frameHeight),
                            dstOffset = destinationOffset,
                            dstSize = IntSize(destinationWidth, destinationHeight)
                        )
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
