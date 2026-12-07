package cz.semestralka.gamevault.model

import androidx.annotation.DrawableRes

data class Game(
    val id: Int,
    val title: String,
    val genre: String,
    val platform: String,
    @DrawableRes val imageRes: Int,
    val isFavorite: Boolean = false
)
