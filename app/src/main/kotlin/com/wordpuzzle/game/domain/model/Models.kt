package com.wordpuzzle.game.domain.model

data class Level(
    val id: Int,
    val difficulty: Difficulty,
    val letters: List<String>,
    val words: List<String>,
    val bonusWords: List<String>
)

enum class Difficulty {
    EASY, MEDIUM, HARD, EXPERT
}

data class LevelProgress(
    val levelId: Int,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val foundWords: Set<String>,
    val foundBonusWords: Set<String>,
    val score: Int
)

data class CrosswordCell(
    val row: Int,
    val col: Int,
    val letter: Char,
    val wordIndex: Int,
    val letterIndex: Int
)

data class CrosswordWord(
    val word: String,
    val startRow: Int,
    val startCol: Int,
    val isHorizontal: Boolean,
    val cells: List<CrosswordCell>
)

data class GameState(
    val level: Level,
    val crosswordWords: List<CrosswordWord>,
    val foundWords: Set<String>,
    val foundBonusWords: Set<String>,
    val currentWord: String,
    val selectedLetterIndices: List<Int>,
    val score: Int,
    val isCompleted: Boolean,
    val isPaused: Boolean,
    val lastWordResult: WordResult?
)

sealed class WordResult {
    data class Valid(val word: String) : WordResult()
    data class Bonus(val word: String) : WordResult()
    object Invalid : WordResult()
    object AlreadyFound : WordResult()
}

data class LetterPosition(
    val letter: String,
    val index: Int,
    val x: Float,
    val y: Float
)
