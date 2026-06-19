package com.wordpuzzle.game.domain.usecase

import com.wordpuzzle.game.domain.model.CrosswordCell
import com.wordpuzzle.game.domain.model.CrosswordWord
import com.wordpuzzle.game.domain.model.Level
import com.wordpuzzle.game.domain.model.LevelProgress
import com.wordpuzzle.game.domain.model.WordResult
import com.wordpuzzle.game.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllLevelsUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(): List<Level> = repository.getAllLevels()
}

class GetLevelUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(id: Int): Level? = repository.getLevelById(id)
}

class GetAllLevelProgressUseCase @Inject constructor(
    private val repository: GameRepository
) {
    operator fun invoke(): Flow<List<LevelProgress>> = repository.getAllLevelProgressFlow()
}

class GetLevelProgressUseCase @Inject constructor(
    private val repository: GameRepository
) {
    operator fun invoke(levelId: Int): Flow<LevelProgress> = repository.getLevelProgressFlow(levelId)
}

class SaveLevelProgressUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(progress: LevelProgress) = repository.saveLevelProgress(progress)
}

class UnlockNextLevelUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(currentLevelId: Int) = repository.unlockNextLevel(currentLevelId)
}

class ResetLevelUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(levelId: Int) = repository.resetLevel(levelId)
}

class ValidateWordUseCase @Inject constructor() {
    operator fun invoke(
        word: String,
        level: Level,
        foundWords: Set<String>,
        foundBonusWords: Set<String>
    ): WordResult {
        val upperWord = word.uppercase()
        return when {
            upperWord in foundWords || upperWord in foundBonusWords -> WordResult.AlreadyFound
            upperWord in level.words -> WordResult.Valid(upperWord)
            upperWord in level.bonusWords -> WordResult.Bonus(upperWord)
            else -> WordResult.Invalid
        }
    }
}

class BuildCrosswordUseCase @Inject constructor() {
    operator fun invoke(words: List<String>): List<CrosswordWord> {
        if (words.isEmpty()) return emptyList()

        val gridSize = 15
        val grid = Array(gridSize) { Array(gridSize) { ' ' } }
        val placed = mutableListOf<CrosswordWord>()

        val sortedWords = words.sortedByDescending { it.length }

        // Place first word horizontally in the center
        val firstWord = sortedWords[0]
        val centerRow = gridSize / 2
        val firstStartCol = (gridSize - firstWord.length) / 2
        placeWord(grid, firstWord, centerRow, firstStartCol, true, placed, 0)

        // Place remaining words
        for (i in 1 until sortedWords.size) {
            val word = sortedWords[i]
            if (!tryPlaceWord(grid, word, placed, i, gridSize)) {
                // Force place if cannot intersect
                forcePlaceWord(grid, word, placed, i, gridSize)
            }
        }

        return placed
    }

    private fun tryPlaceWord(
        grid: Array<Array<Char>>,
        word: String,
        placed: List<CrosswordWord>,
        wordIndex: Int,
        gridSize: Int
    ): Boolean {
        for (placedWord in placed) {
            val isOppositeDir = !placedWord.isHorizontal

            for (ci in placedWord.word.indices) {
                for (wi in word.indices) {
                    if (placedWord.word[ci] != word[wi]) continue

                    val row: Int
                    val col: Int
                    if (placedWord.isHorizontal) {
                        // New word is vertical
                        col = placedWord.startCol + ci
                        row = placedWord.startRow - wi
                        if (canPlaceWord(grid, word, row, col, false, gridSize)) {
                            placeWord(grid, word, row, col, false, placed as MutableList<CrosswordWord>, wordIndex)
                            return true
                        }
                    } else {
                        // New word is horizontal
                        row = placedWord.startRow + ci
                        col = placedWord.startCol - wi
                        if (canPlaceWord(grid, word, row, col, true, gridSize)) {
                            placeWord(grid, word, row, col, true, placed as MutableList<CrosswordWord>, wordIndex)
                            return true
                        }
                    }
                }
            }
        }
        return false
    }

    private fun forcePlaceWord(
        grid: Array<Array<Char>>,
        word: String,
        placed: MutableList<CrosswordWord>,
        wordIndex: Int,
        gridSize: Int
    ) {
        val isHorizontal = wordIndex % 2 == 0
        val offset = (wordIndex / 2) + 1
        if (isHorizontal) {
            val row = (gridSize / 2 + offset).coerceAtMost(gridSize - 1)
            val col = (gridSize - word.length) / 2
            if (canPlaceWord(grid, word, row, col, true, gridSize)) {
                placeWord(grid, word, row, col, true, placed, wordIndex)
            }
        } else {
            val col = (gridSize / 2 + offset).coerceAtMost(gridSize - 1)
            val row = (gridSize - word.length) / 2
            if (canPlaceWord(grid, word, row, col, false, gridSize)) {
                placeWord(grid, word, row, col, false, placed, wordIndex)
            }
        }
    }

    private fun canPlaceWord(
        grid: Array<Array<Char>>,
        word: String,
        startRow: Int,
        startCol: Int,
        isHorizontal: Boolean,
        gridSize: Int
    ): Boolean {
        for (i in word.indices) {
            val row = if (isHorizontal) startRow else startRow + i
            val col = if (isHorizontal) startCol + i else startCol
            if (row < 0 || row >= gridSize || col < 0 || col >= gridSize) return false
            if (grid[row][col] != ' ' && grid[row][col] != word[i]) return false
        }
        return true
    }

    private fun placeWord(
        grid: Array<Array<Char>>,
        word: String,
        startRow: Int,
        startCol: Int,
        isHorizontal: Boolean,
        placed: MutableList<CrosswordWord>,
        wordIndex: Int
    ) {
        val cells = mutableListOf<CrosswordCell>()
        for (i in word.indices) {
            val row = if (isHorizontal) startRow else startRow + i
            val col = if (isHorizontal) startCol + i else startCol
            grid[row][col] = word[i]
            cells.add(CrosswordCell(row, col, word[i], wordIndex, i))
        }
        placed.add(CrosswordWord(word, startRow, startCol, isHorizontal, cells))
    }
}
