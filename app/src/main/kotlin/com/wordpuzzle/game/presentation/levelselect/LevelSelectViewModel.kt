package com.wordpuzzle.game.presentation.levelselect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wordpuzzle.game.domain.model.Difficulty
import com.wordpuzzle.game.domain.model.Level
import com.wordpuzzle.game.domain.model.LevelProgress
import com.wordpuzzle.game.domain.usecase.GetAllLevelProgressUseCase
import com.wordpuzzle.game.domain.usecase.GetAllLevelsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LevelSelectUiState(
    val levelItems: List<LevelItem> = emptyList(),
    val isLoading: Boolean = true,
    val completedCount: Int = 0,
    val totalCount: Int = 0
)

data class LevelItem(
    val level: Level,
    val progress: LevelProgress
)

@HiltViewModel
class LevelSelectViewModel @Inject constructor(
    private val getAllLevelsUseCase: GetAllLevelsUseCase,
    private val getAllLevelProgressUseCase: GetAllLevelProgressUseCase
) : ViewModel() {

    private val _levels = MutableStateFlow<List<Level>>(emptyList())

    val uiState: StateFlow<LevelSelectUiState> = combine(
        _levels,
        getAllLevelProgressUseCase()
    ) { levels, progressList ->
        val items = levels.map { level ->
            val progress = progressList.find { it.levelId == level.id }
                ?: LevelProgress(level.id, level.id == 1, false, emptySet(), emptySet(), 0)
            LevelItem(level, progress)
        }
        LevelSelectUiState(
            levelItems = items,
            isLoading = false,
            completedCount = items.count { it.progress.isCompleted },
            totalCount = items.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LevelSelectUiState()
    )

    init {
        loadLevels()
    }

    private fun loadLevels() {
        viewModelScope.launch {
            _levels.value = getAllLevelsUseCase()
        }
    }

    fun getDifficultyColor(difficulty: Difficulty): Long {
        return when (difficulty) {
            Difficulty.EASY -> 0xFF4CAF50
            Difficulty.MEDIUM -> 0xFFFFA000
            Difficulty.HARD -> 0xFFE53935
            Difficulty.EXPERT -> 0xFF6A1B9A
        }
    }
}
