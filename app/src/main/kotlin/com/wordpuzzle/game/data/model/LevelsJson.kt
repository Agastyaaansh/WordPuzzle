package com.wordpuzzle.game.data.model

import com.google.gson.annotations.SerializedName

data class LevelsJson(
    @SerializedName("levels") val levels: List<LevelJson>
)

data class LevelJson(
    @SerializedName("id") val id: Int,
    @SerializedName("difficulty") val difficulty: String,
    @SerializedName("letters") val letters: List<String>,
    @SerializedName("words") val words: List<String>,
    @SerializedName("bonusWords") val bonusWords: List<String>
)
