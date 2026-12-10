package cz.semestralka.gamevault.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cz.semestralka.gamevault.data.GameRepository
import cz.semestralka.gamevault.model.Game
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(application)

    private val _games = MutableStateFlow(repository.loadGames())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGenre = MutableStateFlow("Vše")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0 = Katalog, 1 = Oblíbené
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _isDarkTheme = MutableStateFlow<Boolean?>(null)
    val isDarkTheme: StateFlow<Boolean?> = _isDarkTheme.asStateFlow()

    // Automaticky generované unikátní žánry z aktuálního seznamu her
    val genres: StateFlow<List<String>> = _games.map { list ->
        listOf("Vše") + list.map { it.genre.trim() }.filter { it.isNotEmpty() }.distinct()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = listOf("Vše")
    )

    // Filtrovaný seznam her pro UI podle hledání, žánru a záložky
    val filteredGames: StateFlow<List<Game>> = combine(
        _games,
        _searchQuery,
        selectedGenre,
        _selectedTab
    ) {games, query, genre, tab ->
        games.filter { game ->
            val matchesSearch = game.title.contains(query, ignoreCase = true) ||
                    game.description.contains(query, ignoreCase = true)
            val matchesGenre = genre == "Vše" || game.genre.equals(genre, ignoreCase = true)
            val matchesTab = tab == 0 || game.isFavorite
            matchesSearch && matchesGenre && matchesTab
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = _games.value
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onGenreSelected(genre: String) {
        _selectedGenre.value = genre
    }

    fun onTabSelected(tab: Int) {
        _selectedTab.value = tab
    }

    fun toggleTheme(currentlyDark: Boolean) {
        _isDarkTheme.value = !currentlyDark
    }

    fun toggleFavorite(gameId: Int) {
        updateAndSave { list ->
            list.map { if (it.id == gameId) it.copy(isFavorite = !it.isFavorite) else it }
        }
    }

    fun setRating(gameId: Int, rating: Int) {
        updateAndSave { list ->
            list.map { if (it.id == gameId) it.copy(rating = rating) else it }
        }
    }

    fun deleteGame(gameId: Int) {
        updateAndSave { list ->
            val update = list.filterNot { it.id == gameId }
            // Pokud se smaže poslední hra vybraného žánru, přepneme filtr zpět na "Vše"
            val remainingGenres = update.map { it.genre.lowercase() }
            if (_selectedGenre.value != "Vše" && _selectedGenre.value.lowercase() !in remainingGenres) {
                _selectedGenre.value = "Vše"
            }
            update
        }
    }

    fun saveGame(game: Game) {
        updateAndSave { list ->
            if (game.id == 0) {
                val nextId = (list.maxOfOrNull { it.id } ?: 0) + 1
                listOf(game.copy(id = nextId)) + list
            } else {
                list.map {if (it.id == game.id) game else it }
            }
        }
    }

    private fun updateAndSave(transform: (List<Game>) -> List<Game>) {
        _games.update { current ->
            val updated = transform(current)
            repository.saveGames(updated)
            updated
        }
    }
}