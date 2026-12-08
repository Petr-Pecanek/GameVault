package cz.semestralka.gamevault.model

import androidx.annotation.DrawableRes
import cz.semestralka.gamevault.R

data class Game(
    val id: Int,
    val title: String,
    val description: String = "",
    val genre: String,
    val platform: String = "PC / Steam",
    val imageName: String = "witcher_3",
    val rating: Int = 0, // 0 = nehodnoceno, 1..5 = hvězdičky
    val isFavorite: Boolean = false
)

object GameImages {
    val availableImages: Map<String, Int> = mapOf(
        "witcher_3" to R.drawable.witcher_3,
        "cyberpunk_2077" to R.drawable.cyberpunk_2077,
        "rdr_2" to R.drawable.rdr_2,
        "dark_souls_3" to R.drawable.dark_souls_3,
        "gta_5" to R.drawable.gta_5,
        "gta_sa" to R.drawable.gta_sa,
        "path_of_exile" to R.drawable.path_of_exile,
        "the_hunter" to R.drawable.the_hunter
    )

    @DrawableRes
    fun getDrawable(imageName: String): Int {
        return availableImages[imageName] ?: R.drawable.witcher_3
    }
}
