package com.wordpuzzle.game.data.repository

import android.content.Context
import com.google.gson.Gson
import com.wordpuzzle.game.data.local.GamePreferencesManager
import com.wordpuzzle.game.data.model.LevelsJson
import com.wordpuzzle.game.domain.model.Difficulty
import com.wordpuzzle.game.domain.model.Level
import com.wordpuzzle.game.domain.model.LevelProgress
import com.wordpuzzle.game.domain.repository.GameRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesManager: GamePreferencesManager,
    private val gson: Gson
) : GameRepository {

    private var cachedLevels: List<Level>? = null

    override suspend fun getAllLevels(): List<Level> {
        return cachedLevels ?: loadLevelsFromAssets().also { cachedLevels = it }
    }

    override suspend fun getLevelById(id: Int): Level? {
        return getAllLevels().find { it.id == id }
    }

    override fun getLevelProgressFlow(levelId: Int): Flow<LevelProgress> {
        return preferencesManager.getLevelProgressFlow(levelId)
    }

    override fun getAllLevelProgressFlow(): Flow<List<LevelProgress>> {
        return preferencesManager.getAllLevelProgressFlow(20)
    }

    override suspend fun saveLevelProgress(progress: LevelProgress) {
        preferencesManager.saveLevelProgress(progress)
    }

    override suspend fun unlockNextLevel(currentLevelId: Int) {
        val nextLevelId = currentLevelId + 1
        if (nextLevelId <= 20) {
            preferencesManager.unlockLevel(nextLevelId)
        }
    }

    override suspend fun resetLevel(levelId: Int) {
        preferencesManager.resetLevel(levelId)
    }

    private fun loadLevelsFromAssets(): List<Level> {
        return try {
            val json = context.assets.open("levels.json")
                .bufferedReader()
                .use { it.readText() }
            val levelsJson = gson.fromJson(json, LevelsJson::class.java)
            levelsJson.levels.map { levelJson ->
                Level(
                    id = levelJson.id,
                    difficulty = Difficulty.valueOf(levelJson.difficulty),
                    letters = levelJson.letters,
                    words = levelJson.words.map { it.uppercase() },
                    bonusWords = levelJson.bonusWords.map { it.uppercase() }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
