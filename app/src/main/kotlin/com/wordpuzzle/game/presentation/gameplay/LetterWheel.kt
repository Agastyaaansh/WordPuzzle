package com.wordpuzzle.game.presentation.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wordpuzzle.game.domain.model.LetterPosition
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun LetterWheel(
    letters: List<String>,
    selectedIndices: List<Int>,
    onSelectionChanged: (List<Int>, String) -> Unit,
    onSelectionComplete: () -> Unit,
    primaryColor: Color,
    onPrimaryColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 280.dp
) {
    val density = LocalDensity.current
    val sizePx = with(density) { size.toPx() }
    val centerX = sizePx / 2f
    val centerY = sizePx / 2f

    // Radius for letter positions — scales with number of letters
    val outerRadius = sizePx * 0.36f
    val letterRadius = sizePx * 0.072f

    // Calculate letter positions in a circle
    val letterPositions = remember(letters) {
        letters.mapIndexed { index, letter ->
            val angle = (2 * Math.PI * index / letters.size) - Math.PI / 2
            LetterPosition(
                letter = letter,
                index = index,
                x = centerX + (outerRadius * cos(angle)).toFloat(),
                y = centerY + (outerRadius * sin(angle)).toFloat()
            )
        }
    }

    val currentSelectedIndices = remember { mutableStateListOf<Int>() }
    var currentDragOffset by remember { mutableStateOf<Offset?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    // Scale animations for each letter
    val letterScales = letters.indices.map { index ->
        animateFloatAsState(
            targetValue = if (index in selectedIndices) 1.25f else 1f,
            animationSpec = spring(dampingRatio = 0.6f),
            label = "letter_scale_$index"
        )
    }

    // Sync external selectedIndices → local
    LaunchedEffect(selectedIndices) {
        currentSelectedIndices.clear()
        currentSelectedIndices.addAll(selectedIndices)
    }

    fun findLetterAt(x: Float, y: Float): Int? {
        return letterPositions.minByOrNull { pos ->
            sqrt((x - pos.x).pow(2) + (y - pos.y).pow(2))
        }?.takeIf { pos ->
            sqrt((x - pos.x).pow(2) + (y - pos.y).pow(2)) <= letterRadius * 1.5f
        }?.index
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(letters) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentSelectedIndices.clear()
                            val hitIndex = findLetterAt(offset.x, offset.y)
                            hitIndex?.let {
                                currentSelectedIndices.add(it)
                                currentDragOffset = Offset(
                                    letterPositions[it].x,
                                    letterPositions[it].y
                                )
                                onSelectionChanged(
                                    currentSelectedIndices.toList(),
                                    currentSelectedIndices.joinToString("") { i -> letters[i] }
                                )
                            }
                        },
                        onDrag = { change, _ ->
                            currentDragOffset = change.position
                            val hitIndex = findLetterAt(change.position.x, change.position.y)
                            if (hitIndex != null && hitIndex !in currentSelectedIndices) {
                                currentSelectedIndices.add(hitIndex)
                                onSelectionChanged(
                                    currentSelectedIndices.toList(),
                                    currentSelectedIndices.joinToString("") { i -> letters[i] }
                                )
                            }
                        },
                        onDragEnd = {
                            currentDragOffset = null
                            onSelectionComplete()
                        },
                        onDragCancel = {
                            currentDragOffset = null
                            currentSelectedIndices.clear()
                            onSelectionChanged(emptyList(), "")
                        }
                    )
                }
        ) {
            drawWheelBackground(
                centerX = centerX,
                centerY = centerY,
                outerRadius = outerRadius,
                primaryColor = primaryColor
            )

            // Draw connection lines between selected letters
            if (currentSelectedIndices.size > 1) {
                for (i in 0 until currentSelectedIndices.size - 1) {
                    val from = letterPositions[currentSelectedIndices[i]]
                    val to = letterPositions[currentSelectedIndices[i + 1]]
                    drawLine(
                        color = onPrimaryColor.copy(alpha = 0.6f),
                        start = Offset(from.x, from.y),
                        end = Offset(to.x, to.y),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Draw line from last selected letter to current drag position
            if (currentSelectedIndices.isNotEmpty() && currentDragOffset != null) {
                val lastSelected = letterPositions[currentSelectedIndices.last()]
                drawLine(
                    color = onPrimaryColor.copy(alpha = 0.4f),
                    start = Offset(lastSelected.x, lastSelected.y),
                    end = currentDragOffset!!,
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }

            // Draw letter circles
            letterPositions.forEachIndexed { index, pos ->
                val isSelected = index in currentSelectedIndices
                val scale = letterScales[index].value
                val selectionOrder = currentSelectedIndices.indexOf(index)

                drawLetterCircle(
                    x = pos.x,
                    y = pos.y,
                    letter = pos.letter,
                    radius = letterRadius * scale,
                    isSelected = isSelected,
                    selectionOrder = if (selectionOrder >= 0) selectionOrder + 1 else -1,
                    primaryColor = primaryColor,
                    onPrimaryColor = onPrimaryColor
                )
            }
        }
    }
}

private fun DrawScope.drawWheelBackground(
    centerX: Float,
    centerY: Float,
    outerRadius: Float,
    primaryColor: Color
) {
    // Outer ring
    drawCircle(
        color = primaryColor.copy(alpha = 0.08f),
        radius = outerRadius + 40f,
        center = Offset(centerX, centerY)
    )
    drawCircle(
        color = primaryColor.copy(alpha = 0.04f),
        radius = outerRadius + 60f,
        center = Offset(centerX, centerY)
    )
    // Center dot
    drawCircle(
        color = primaryColor.copy(alpha = 0.15f),
        radius = 24f,
        center = Offset(centerX, centerY)
    )
    drawCircle(
        color = primaryColor.copy(alpha = 0.3f),
        radius = 12f,
        center = Offset(centerX, centerY)
    )
}

private fun DrawScope.drawLetterCircle(
    x: Float,
    y: Float,
    letter: String,
    radius: Float,
    isSelected: Boolean,
    selectionOrder: Int,
    primaryColor: Color,
    onPrimaryColor: Color
) {
    val center = Offset(x, y)

    // Shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.15f),
        radius = radius + 3f,
        center = center.copy(y = center.y + 4f)
    )

    // Background circle
    drawCircle(
        color = if (isSelected) primaryColor else Color.White,
        radius = radius,
        center = center
    )

    // Border
    drawCircle(
        color = if (isSelected) primaryColor.copy(alpha = 0.8f) else primaryColor.copy(alpha = 0.3f),
        radius = radius,
        center = center,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (isSelected) 3f else 2f)
    )

    // Letter text
    drawIntoCanvas { canvas ->
        val paint = android.graphics.Paint().apply {
            color = if (isSelected) onPrimaryColor.toArgb() else primaryColor.toArgb()
            textSize = radius * 1.1f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.DEFAULT,
                android.graphics.Typeface.BOLD
            )
        }
        canvas.nativeCanvas.drawText(
            letter,
            x,
            y + (paint.textSize * 0.36f),
            paint
        )
    }
}
