package cz.semestralka.gamevault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.semestralka.gamevault.model.Game
import cz.semestralka.gamevault.ui.theme.GameVaultTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            GameVaultApp(windowSizeClass)
        }
    }
}

// Dočasná statická data (v dalším kroku je přesuneme do ViewModelu a JSONu)
private val sampleGames = listOf(
    Game(1, "Zaklínač 3: Divoký hon", "RPG", "PC / Steam", R.drawable.witcher_3, isFavorite = true),
    Game(2, "Cyberpunk 2077", "RPG", "PC / GOG", R.drawable.cyberpunk_2077, isFavorite = true),
    Game(3, "Red Dead Redemption 2", "Akční", "PC / Rockstar", R.drawable.rdr_2),
    Game(4, "Dark Souls III", "RPG", "PC / Steam", R.drawable.dark_souls_3),
    Game(5, "Grand Theft Auto V", "Akční", "PC / Rockstar", R.drawable.gta_5),
    Game(6, "GTA: San Andreas", "Akční", "PC / Steam", R.drawable.gta_sa),
    Game(7, "Path of Exile", "RPG", "PC / Steam", R.drawable.path_of_exile),
    Game(8, "theHunter: Call of the Wild", "Simulátor", "PC / Steam", R.drawable.the_hunter)
)

private data class GenreItem(val name: String, val icon: ImageVector)

private val genres = listOf(
    GenreItem("Vše", Icons.Default.Home),
    GenreItem("RPG", Icons.Default.Star),
    GenreItem("Akční", Icons.Default.PlayArrow),
    GenreItem("Simulátor", Icons.Default.Favorite)
)

@Composable
fun GameVaultApp(windowSize: WindowSizeClass) {
    // Dočasný stav UI pro vyzkoušení rozhraní
    var searchQuery by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("Vše") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Katalog, 1 = Oblíbené
    var games by remember { mutableStateOf(sampleGames) }

    val filteredGames = games.filter { game ->
        val matchesSearch = game.title.contains(searchQuery, ignoreCase = true)
        val matchesGenre = selectedGenre == "Vše" || game.genre == selectedGenre
        val matchesTab = selectedTab == 0 || game.isFavorite
        matchesSearch && matchesGenre && matchesTab
    }

    val isLandscape = windowSize.widthSizeClass != WindowWidthSizeClass.Compact

    GameVaultTheme {
        if (isLandscape) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Row {
                    GameNavigationRail(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                    CatalogContent(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedGenre = selectedGenre,
                        onGenreSelected = { selectedGenre = it },
                        games = filteredGames,
                        onToggleFavorite = { gameId ->
                            games = games.map {
                                if (it.id == gameId) it.copy(isFavorite = !it.isFavorite) else it
                            }
                        },
                        isLandscape = true
                    )
                }
            }
        } else {
            Scaffold(
                bottomBar = {
                    GameBottomNavigation(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                }
            ) { padding ->
                CatalogContent(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    selectedGenre = selectedGenre,
                    onGenreSelected = { selectedGenre = it },
                    games = filteredGames,
                    onToggleFavorite = { gameId ->
                        games = games.map {
                            if (it.id == gameId) it.copy(isFavorite = !it.isFavorite) else it
                        }
                    },
                    isLandscape = false,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun CatalogContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedGenre: String,
    onGenreSelected: (String) -> Unit,
    games: List<Game>,
    onToggleFavorite: (Int) -> Unit,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Spacer(Modifier.height(12.dp))
        SearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Text(
            text = "Žánry",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        GenreRow(
            selectedGenre = selectedGenre,
            onGenreSelected = onGenreSelected
        )

        Text(
            text = "Katalog her (${games.size})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        if (isLandscape) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(games, key = { it.id }) { game ->
                    GameCard(game = game, onToggleFavorite = { onToggleFavorite(game.id) })
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(games, key = { it.id }) { game ->
                    GameCard(game = game, onToggleFavorite = { onToggleFavorite(game.id) })
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Hledat") },
        placeholder = { Text("Hledat hru...") },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    )
}

@Composable
fun GenreRow(
    selectedGenre: String,
    onGenreSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier
    ) {
        items(genres) { genre ->
            val isSelected = genre.name == selectedGenre
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onGenreSelected(genre.name) }
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = genre.icon,
                            contentDescription = genre.name,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = genre.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun GameCard(
    game: Game,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Image(
                painter = painterResource(game.imageRes),
                contentDescription = game.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${game.genre} • ${game.platform}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (game.isFavorite) Icons.Default.Favorite
                        else Icons.Default.FavoriteBorder,
                        contentDescription = "Oblíbené",
                        tint = if (game.isFavorite) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun GameBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Katalog") },
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
            label = { Text("Oblíbené") },
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) }
        )
    }
}

@Composable
private fun GameNavigationRail(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.padding(horizontal = 8.dp),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NavigationRailItem(
                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                label = { Text("Katalog") },
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )
            Spacer(Modifier.height(12.dp))
            NavigationRailItem(
                icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                label = { Text("Oblíbené") },
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
        }
    }
}