package com.wordpuzzle.game.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.wordpuzzle.game.domain.model.LevelProgress
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "word_puzzle_prefs")

@Singleton
class GamePreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private val dataStore = context.dataStore

    private fun unlockedKey(levelId: Int) = booleanPreferencesKey("level_${levelId}_unlocked")
    private fun completedKey(levelId: Int) = booleanPreferencesKey("level_${levelId}_completed")
    private fun foundWordsKey(levelId: Int) = stringPreferencesKey("level_${levelId}_found_words")
    private fun foundBonusWordsKey(levelId: Int) = stringPreferencesKey("level_${levelId}_found_bonus_words")
    private fun scoreKey(levelId: Int) = intPreferencesKey("level_${levelId}_score")

    fun getLevelProgressFlow(levelId: Int): Flow<LevelProgress> {
        return dataStore.data.map { prefs ->
            val foundWordsJson = prefs[foundWordsKey(levelId)] ?: "[]"
            val foundBonusWordsJson = prefs[foundBonusWordsKey(levelId)] ?: "[]"
            val type = object : TypeToken<Set<String>>() {}.type
            LevelProgress(
                levelId = levelId,
                isUnlocked = if (levelId == 1) true else prefs[unlockedKey(levelId)] ?: false,
                isCompleted = prefs[completedKey(levelId)] ?: false,
                foundWords = gson.fromJson(foundWordsJson, type) ?: emptySet(),
                foundBonusWords = gson.fromJson(foundBonusWordsJson, type) ?: emptySet(),
                score = prefs[scoreKey(levelId)] ?: 0
            )
        }
    }

    fun getAllLevelProgressFlow(totalLevels: Int): Flow<List<LevelProgress>> {
        return dataStore.data.map { prefs ->
            (1..totalLevels).map { levelId ->
                val foundWordsJson = prefs[foundWordsKey(levelId)] ?: "[]"
                val foundBonusWordsJson = prefs[foundBonusWordsKey(levelId)] ?: "[]"
                val type = object : TypeToken<Set<String>>() {}.type
                LevelProgress(
                    levelId = levelId,
                    isUnlocked = if (levelId == 1) true else prefs[unlockedKey(levelId)] ?: false,
                    isCompleted = prefs[completedKey(levelId)] ?: false,
                    foundWords = gson.fromJson(foundWordsJson, type) ?: emptySet(),
                    foundBonusWords = gson.fromJson(foundBonusWordsJson, type) ?: emptySet(),
                    score = prefs[scoreKey(levelId)] ?: 0
                )
            }
        }
    }

    suspend fun saveLevelProgress(progress: LevelProgress) {
        dataStore.edit { prefs ->
            prefs[unlockedKey(progress.levelId)] = progress.isUnlocked
            prefs[completedKey(progress.levelId)] = progress.isCompleted
            prefs[foundWordsKey(progress.levelId)] = gson.toJson(progress.foundWords)
            prefs[foundBonusWordsKey(progress.levelId)] = gson.toJson(progress.foundBonusWords)
            prefs[scoreKey(progress.levelId)] = progress.score
        }
    }

    suspend fun unlockLevel(levelId: Int) {
        dataStore.edit { prefs ->
            prefs[unlockedKey(levelId)] = true
        }
    }

    suspend fun resetLevel(levelId: Int) {
        dataStore.edit { prefs ->
            prefs[completedKey(levelId)] = false
            prefs[foundWordsKey(levelId)] = "[]"
            prefs[foundBonusWordsKey(levelId)] = "[]"
            prefs[scoreKey(levelId)] = 0
        }
    }
}
