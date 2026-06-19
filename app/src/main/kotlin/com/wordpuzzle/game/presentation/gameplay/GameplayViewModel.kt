package com.wordpuzzle.game.presentation.gameplay

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wordpuzzle.game.domain.model.CrosswordWord
import com.wordpuzzle.game.domain.model.GameState
import com.wordpuzzle.game.domain.model.Level
import com.wordpuzzle.game.domain.model.LevelProgress
import com.wordpuzzle.game.domain.model.WordResult
import com.wordpuzzle.game.domain.usecase.BuildCrosswordUseCase
import com.wordpuzzle.game.domain.usecase.GetLevelProgressUseCase
import com.wordpuzzle.game.domain.usecase.GetLevelUseCase
import com.wordpuzzle.game.domain.usecase.ResetLevelUseCase
import com.wordpuzzle.game.domain.usecase.SaveLevelProgressUseCase
import com.wordpuzzle.game.domain.usecase.UnlockNextLevelUseCase
import com.wordpuzzle.game.domain.usecase.ValidateWordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val KEY_FOUND_WORDS = "found_words"
private const val KEY_FOUND_BONUS = "found_bonus_words"
private const val KEY_SCORE = "score"

@HiltViewModel
class GameplayViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getLevelUseCase: GetLevelUseCase,
    private val getLevelProgressUseCase: GetLevelProgressUseCase,
    private val saveLevelProgressUseCase: SaveLevelProgressUseCase,
    private val unlockNextLevelUseCase: UnlockNextLevelUseCase,
    private val resetLevelUseCase: ResetLevelUseCase,
    private val validateWordUseCase: ValidateWordUseCase,
    private val buildCrosswordUseCase: BuildCrosswordUseCase
) : ViewModel() {

    private val levelId: Int = savedStateHandle.get<Int>("levelId") ?: 1

    private val _gameState = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    // Survive config changes via SavedStateHandle
    private val savedFoundWords: MutableSet<String> =
        savedStateHandle.get<Array<String>>(KEY_FOUND_WORDS)?.toMutableSet() ?: mutableSetOf()
    private val savedFoundBonus: MutableSet<String> =
        savedStateHandle.get<Array<String>>(KEY_FOUND_BONUS)?.toMutableSet() ?: mutableSetOf()
    private var savedScore: Int = savedStateHandle.get<Int>(KEY_SCORE) ?: 0

    private val savedState = savedStateHandle

    init {
        loadLevel()
    }

    private fun loadLevel() {
        viewModelScope.launch {
            val level = getLevelUseCase(levelId)
            if (level == null) {
                _gameState.value = GameUiState.Error("Level not found")
                return@launch
            }

            val progress = getLevelProgressUseCase(levelId).first()
            val foundWords = if (savedFoundWords.isNotEmpty()) savedFoundWords else progress.foundWords.toMutableSet()
            val foundBonus = if (savedFoundBonus.isNotEmpty()) savedFoundBonus else progress.foundBonusWords.toMutableSet()
            val score = if (savedScore > 0) savedScore else progress.score
            val crosswordWords = buildCrosswordUseCase(level.words)

            _gameState.value = GameUiState.Playing(
                GameState(
                    level = level,
                    crosswordWords = crosswordWords,
                    foundWords = foundWords,
                    foundBonusWords = foundBonus,
                    currentWord = "",
                    selectedLetterIndices = emptyList(),
                    score = score,
                    isCompleted = progress.isCompleted || foundWords.containsAll(level.words),
                    isPaused = false,
                    lastWordResult = null
                )
            )
        }
    }

    fun onLetterSelected(indices: List<Int>, word: String) {
        val current = currentPlayingState() ?: return
        val updated = current.copy(
            selectedLetterIndices = indices,
            currentWord = word
        )
        updatePlayingState(updated)
    }

    fun onWordSubmitted() {
        val current = currentPlayingState() ?: return
        val word = current.currentWord.uppercase()
        if (word.length < 2) {
            clearSelection()
            return
        }

        val result = validateWordUseCase(word, current.level, current.foundWords, current.foundBonusWords)

        val newFoundWords = current.foundWords.toMutableSet()
        val newFoundBonus = current.foundBonusWords.toMutableSet()
        var newScore = current.score

        when (result) {
            is WordResult.Valid -> {
                newFoundWords.add(word)
                newScore += word.length * 10
            }
            is WordResult.Bonus -> {
                newFoundBonus.add(word)
                newScore += word.length * 15
            }
            else -> {}
        }

        val isCompleted = newFoundWords.containsAll(current.level.words)

        val updated = current.copy(
            foundWords = newFoundWords,
            foundBonusWords = newFoundBonus,
            score = newScore,
            currentWord = "",
            selectedLetterIndices = emptyList(),
            isCompleted = isCompleted,
            lastWordResult = result
        )
        updatePlayingState(updated)

        // Persist saved state
        savedState[KEY_FOUND_WORDS] = newFoundWords.toTypedArray()
        savedState[KEY_FOUND_BONUS] = newFoundBonus.toTypedArray()
        savedState[KEY_SCORE] = newScore

        // Save to DataStore
        viewModelScope.launch {
            saveLevelProgressUseCase(
                LevelProgress(
                    levelId = levelId,
                    isUnlocked = true,
                    isCompleted = isCompleted,
                    foundWords = newFoundWords,
                    foundBonusWords = newFoundBonus,
                    score = newScore
                )
            )
            if (isCompleted) {
                unlockNextLevelUseCase(levelId)
            }
        }
    }

    fun clearSelection() {
        val current = currentPlayingState() ?: return
        updatePlayingState(current.copy(selectedLetterIndices = emptyList(), currentWord = ""))
    }

    fun clearLastWordResult() {
        val current = currentPlayingState() ?: return
        updatePlayingState(current.copy(lastWordResult = null))
    }

    fun pauseGame() {
        val current = currentPlayingState() ?: return
        updatePlayingState(current.copy(isPaused = true))
    }

    fun resumeGame() {
        val current = currentPlayingState() ?: return
        updatePlayingState(current.copy(isPaused = false))
    }

    fun restartLevel() {
        viewModelScope.launch {
            resetLevelUseCase(levelId)
            savedFoundWords.clear()
            savedFoundBonus.clear()
            savedScore = 0
            savedState[KEY_FOUND_WORDS] = arrayOf<String>()
            savedState[KEY_FOUND_BONUS] = arrayOf<String>()
            savedState[KEY_SCORE] = 0
            loadLevel()
        }
    }

    private fun currentPlayingState(): GameState? {
        return (_gameState.value as? GameUiState.Playing)?.gameState
    }

    private fun updatePlayingState(gameState: GameState) {
        _gameState.update { GameUiState.Playing(gameState) }
    }
}

sealed class GameUiState {
    object Loading : GameUiState()
    data class Playing(val gameState: GameState) : GameUiState()
    data class Error(val message: String) : GameUiState()
}
