package cz.semestralka.gamevault.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import cz.semestralka.gamevault.model.Game
import java.io.File

class GameRepository(context: Context) {
    private val file = File(context.filesDir, "games.json");
    private val gson = Gson();

    fun loadGames(): List<Game> {
        if (!file.exists()) {
            val initialGames = getDefaultGames()
            saveGames(initialGames)
            return initialGames
        }
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<Game>>() {}.type
            gson.fromJson(json, type) ?: getDefaultGames()
        } catch (e: Exception) {
            getDefaultGames()
        }
    }

    fun saveGames(games: List<Game>) {
        file.writeText(gson.toJson(games))
    }

    private fun getDefaultGames(): List<Game> = listOf(
        Game(
            id = 1,
            title = "Zaklínač 3: Divoký hon",
            description = "Příběhové RPG v otevřeném světě o zaklínači Geraltovi z Rivie.",
            genre = "RPG",
            platform = "PC / Steam",
            imageName = "witcher_3",
            rating = 5,
            isFavorite = true
        ),
        Game(
            id = 2,
            title = "Cyberpunk 2077",
            description = "Akční RPG zasazené do futuristického megaměsta Night City.",
            genre = "RPG",
            platform = "PC / GOG",
            imageName = "cyberpunk_2077",
            rating = 4,
            isFavorite = true
        ),
        Game(
            id = 3,
            title = "Red Dead Redemption 2",
            description = "Výpravný western o gangu psanců na sklonku éry Divokého západu.",
            genre = "Akční",
            platform = "PC / Rockstar",
            imageName = "rdr_2",
            rating = 5
        ),
        Game(
            id = 4,
            title = "Dark Souls III",
            description = "Temné akční RPG známé vysokou obtížností a propracovanými souboji.",
            genre = "RPG",
            platform = "PC / Steam",
            imageName = "dark_souls_3",
            rating = 5
        ),
        Game(
            id = 5,
            title = "Grand Theft Auto V",
            description = "Kriminální akce v otevřeném světě Los Santos s trojicí hlavních hrdinů.",
            genre = "Akční",
            platform = "PC / Rockstar",
            imageName = "gta_5",
            rating = 4
        ),
        Game(
            id = 6,
            title = "GTA: San Andreas",
            description = "Kultovní městská akce z 90. let s Carlem Johnsonem v hlavní roli.",
            genre = "Akční",
            platform = "PC / Steam",
            imageName = "gta_sa",
            rating = 5
        ),
        Game(
            id = 7,
            title = "Path of Exile",
            description = "Temné izometrické akční RPG s obrovským stromem dovedností.",
            genre = "RPG",
            platform = "PC / Steam",
            imageName = "path_of_exile",
            rating = 4
        ),
        Game(
            id = 8,
            title = "theHunter: Call of the Wild",
            description = "Realistický lovecký simulátor v rozsáhlých přírodních rezervacích.",
            genre = "Simulátor",
            platform = "PC / Steam",
            imageName = "the_hunter",
            rating = 4
        )
    )
}