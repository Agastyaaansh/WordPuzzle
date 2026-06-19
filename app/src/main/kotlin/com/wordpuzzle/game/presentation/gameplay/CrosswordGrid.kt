package com.wordpuzzle.game.presentation.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wordpuzzle.game.domain.model.CrosswordWord

@Composable
fun CrosswordGrid(
    crosswordWords: List<CrosswordWord>,
    foundWords: Set<String>,
    modifier: Modifier = Modifier
) {
    if (crosswordWords.isEmpty()) return

    // Find bounding box
    val allCells = crosswordWords.flatMap { it.cells }
    val minRow = allCells.minOf { it.row }
    val maxRow = allCells.maxOf { it.row }
    val minCol = allCells.minOf { it.col }
    val maxCol = allCells.maxOf { it.col }
    val rows = maxRow - minRow + 1
    val cols = maxCol - minCol + 1

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        val cellSize: Dp = minOf(
            (maxWidth / cols),
            (maxHeight / rows),
            38.dp
        )
        val density = LocalDensity.current
        val cellSizePx = with(density) { cellSize.toPx() }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val gridWidth = cellSize * cols
            val gridHeight = cellSize * rows

            Box(
                modifier = Modifier
                    .size(gridWidth, gridHeight)
            ) {
                crosswordWords.forEach { cw ->
                    val isFound = cw.word in foundWords
                    cw.cells.forEach { cell ->
                        val normalizedRow = cell.row - minRow
                        val normalizedCol = cell.col - minCol
                        CrosswordCell(
                            letter = cell.letter,
                            isRevealed = isFound,
                            cellSize = cellSize,
                            xOffset = cellSize * normalizedCol,
                            yOffset = cellSize * normalizedRow
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CrosswordCell(
    letter: Char,
    isRevealed: Boolean,
    cellSize: Dp,
    xOffset: Dp,
    yOffset: Dp
) {
    val scale by animateFloatAsState(
        targetValue = if (isRevealed) 1f else 0.95f,
        animationSpec = tween(300),
        label = "cell_scale"
    )

    val bgColor = if (isRevealed) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val textColor = if (isRevealed) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        Color.Transparent
    }

    Box(
        modifier = Modifier
            .size(cellSize)
            .offset { IntOffset(xOffset.roundToPx(), yOffset.roundToPx()) }
            .padding(2.dp)
            .scale(scale)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = if (isRevealed) 0f else 0.4f),
                shape = RoundedCornerShape(4.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.toString(),
            color = textColor,
            fontSize = (cellSize.value * 0.52f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
