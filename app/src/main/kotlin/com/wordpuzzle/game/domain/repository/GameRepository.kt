package com.wordpuzzle.game.domain.repository

import com.wordpuzzle.game.domain.model.Level
import com.wordpuzzle.game.domain.model.LevelProgress
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun getAllLevels(): List<Level>
    suspend fun getLevelById(id: Int): Level?
    fun getLevelProgressFlow(levelId: Int): Flow<LevelProgress>
    fun getAllLevelProgressFlow(): Flow<List<LevelProgress>>
    suspend fun saveLevelProgress(progress: LevelProgress)
    suspend fun unlockNextLevel(currentLevelId: Int)
    suspend fun resetLevel(levelId: Int)
}
