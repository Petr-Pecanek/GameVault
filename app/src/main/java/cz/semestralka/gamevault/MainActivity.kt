package cz.semestralka.gamevault

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.semestralka.gamevault.model.Game
import cz.semestralka.gamevault.model.GameImages
import cz.semestralka.gamevault.ui.theme.GameVaultTheme
import cz.semestralka.gamevault.viewmodel.GameViewModel
import java.io.File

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

// Zkopíruje vybraný obrázek z galerie do interního úložiště aplikace, aby fungoval i po restartu
private fun copyImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val fileName = "custom_${System.currentTimeMillis()}.jpg"
        val destFile = File(context.filesDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        fileName
    } catch (e: Exception) {
        null
    }
}

@Composable
fun GameVaultApp(
    windowSize: WindowSizeClass,
    gameViewModel: GameViewModel = viewModel()
) {
    val searchQuery by gameViewModel.searchQuery.collectAsState()
    val selectedGenre by gameViewModel.selectedGenre.collectAsState()
    val selectedTab by gameViewModel.selectedTab.collectAsState()
    val genres by gameViewModel.genres.collectAsState()
    val filteredGames by gameViewModel.filteredGames.collectAsState()
    val isDarkTheme by gameViewModel.isDarkTheme.collectAsState()

    var dialogGame by remember { mutableStateOf<Game?>(null) }
    var gameToDelete by remember { mutableStateOf<Game?>(null) }

    val isLandscape = windowSize.widthSizeClass != WindowWidthSizeClass.Compact

    GameVaultTheme(darkTheme = isDarkTheme) {
        if (isLandscape) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Row {
                    GameNavigationRail(
                        selectedTab = selectedTab,
                        onTabSelected = gameViewModel::onTabSelected,
                        onAddClick = { dialogGame = Game(id = 0, title = "", genre = "") }
                    )
                    CatalogContent(
                        searchQuery = searchQuery,
                        onSearchQueryChange = gameViewModel::onSearchQueryChange,
                        genres = genres,
                        selectedGenre = selectedGenre,
                        onGenreSelected = gameViewModel::onGenreSelected,
                        games = filteredGames,
                        onToggleFavorite = gameViewModel::toggleFavorite,
                        onDeleteGame = { gameToDelete = it },
                        onEditGame = { dialogGame = it },
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = gameViewModel::toggleTheme,
                        onRatingChange = gameViewModel::setRating,
                        isLandscape = true
                    )
                }
            }
        } else {
            Scaffold(
                bottomBar = {
                    GameBottomNavigation(
                        selectedTab = selectedTab,
                        onTabSelected = gameViewModel::onTabSelected,
                        onAddClick = { dialogGame = Game(id = 0, title = "", genre = "") }
                    )
                }
            ) { padding ->
                CatalogContent(
                    searchQuery = searchQuery,
                    onSearchQueryChange = gameViewModel::onSearchQueryChange,
                    genres = genres,
                    selectedGenre = selectedGenre,
                    onGenreSelected = gameViewModel::onGenreSelected,
                    games = filteredGames,
                    onToggleFavorite = gameViewModel::toggleFavorite,
                    onDeleteGame = { gameToDelete = it },
                    onEditGame = { dialogGame = it },
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = gameViewModel::toggleTheme,
                    onRatingChange = gameViewModel::setRating,
                    isLandscape = false,
                    modifier = Modifier.padding(padding)
                )
            }
        }

        dialogGame?.let { game ->
            GameFormDialog(
                initialGame = game,
                existingGenres = genres.filter { it != "Vše" },
                onDismiss = { dialogGame = null },
                onConfirm = { savedGame ->
                    gameViewModel.saveGame(savedGame)
                    dialogGame = null
                }
            )
        }

        gameToDelete?.let { game ->
            AlertDialog(
                onDismissRequest = { gameToDelete = null },
                title = { Text("Odstranit hru?") },
                text = { Text("Opravdu chceš odstranit hru „${game.title}“ z katalogu?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            gameViewModel.deleteGame(game.id)
                            gameToDelete = null
                        }
                    ) {
                        Text("Smazat", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { gameToDelete = null }) {
                        Text("Zrušit")
                    }
                }
            )
        }
    }
}

@Composable
fun CatalogContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    genres: List<String>,
    selectedGenre: String,
    onGenreSelected: (String) -> Unit,
    games: List<Game>,
    onToggleFavorite: (Int) -> Unit,
    onDeleteGame: (Game) -> Unit,
    onEditGame: (Game) -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onRatingChange: (Int, Int) -> Unit,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            SearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FilledTonalIconButton(
                onClick = onToggleTheme,
                modifier = Modifier.size(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = if (isDarkTheme) "☀️" else "🌙",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Text(
            text = "Žánry",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        GenreRow(
            genres = genres,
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
                    GameCard(
                        game = game,
                        onToggleFavorite = { onToggleFavorite(game.id) },
                        onDeleteClick = { onDeleteGame(game) },
                        onEditClick = { onEditGame(game) },
                        onRatingChange = { newRating -> onRatingChange(game.id, newRating) }
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(games, key = { it.id }) { game ->
                    GameCard(
                        game = game,
                        onToggleFavorite = { onToggleFavorite(game.id) },
                        onDeleteClick = { onDeleteGame(game) },
                        onEditClick = { onEditGame(game) },
                        onRatingChange = { newRating -> onRatingChange(game.id, newRating) }
                    )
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
        modifier = modifier.heightIn(min = 56.dp)
    )
}

@Composable
fun GenreRow(
    genres: List<String>,
    selectedGenre: String,
    onGenreSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier
    ) {
        items(genres) { genreName ->
            val isSelected = genreName.equals(selectedGenre, ignoreCase = true)
            val icon = when (genreName.lowercase()) {
                "vše" -> Icons.Default.Home
                "rpg" -> Icons.Default.Star
                "akční" -> Icons.Default.PlayArrow
                "simulátor" -> Icons.Default.Build
                else -> Icons.Default.List
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onGenreSelected(genreName) }
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = genreName,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = genreName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun GameCoverImage(
    imageName: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val drawableRes = GameImages.getDrawable(imageName)

    when {
        // 1. Vestavěný obrázek v drawable
        drawableRes != null -> {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        // 2. Vlastní obrázek nahraný z galerie telefonu
        imageName.startsWith("custom_") -> {
            val bitmap = remember(imageName) {
                val file = File(context.filesDir, imageName)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                )
            } else {
                DefaultCoverPlaceholder(modifier)
            }
        }
        // 3. Neutrální výchozí náhled
        else -> {
            DefaultCoverPlaceholder(modifier)
        }
    }
}

@Composable
private fun DefaultCoverPlaceholder(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "Bez náhledu",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun GameCard(
    game: Game,
    onToggleFavorite: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            GameCoverImage(
                imageName = game.imageName,
                contentDescription = game.title,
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
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (game.description.isNotBlank()) {
                        Text(
                            text = game.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        for (star in 1..5) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Hodnocení $star",
                                tint = if (star <= game.rating) Color(0xFFFFB300)
                                else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        onRatingChange(if (game.rating == star) 0 else star)
                                    }
                            )
                        }
                    }
                }
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Upravit hru",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Smazat hru",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun GameFormDialog(
    initialGame: Game,
    existingGenres: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (Game) -> Unit
) {
    val context = LocalContext.current
    val isEditing = initialGame.id != 0
    var title by remember { mutableStateOf(initialGame.title) }
    var description by remember { mutableStateOf(initialGame.description) }
    var genre by remember { mutableStateOf(initialGame.genre) }
    var platform by remember { mutableStateOf(initialGame.platform) }
    var selectedImageName by remember { mutableStateOf(initialGame.imageName) }

    // Spouštěč systémové galerie pro výběr obrázku
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedName = copyImageToInternalStorage(context, uri)
            if (savedName != null) {
                selectedImageName = savedName
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Upravit hru" else "Přidat novou hru") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Název hry *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Popis hry") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Žánr (nebo vyber níže) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (existingGenres.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(existingGenres) { existing ->
                            FilterChip(
                                selected = genre.equals(existing, ignoreCase = true),
                                onClick = { genre = existing },
                                label = { Text(existing) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = platform,
                    onValueChange = { platform = it },
                    label = { Text("Platforma") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Náhled hry:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text("Z galerie")
                    }
                }

                // Náhled aktuálně vybraného obrázku
                GameCoverImage(
                    imageName = selectedImageName,
                    contentDescription = "Vybraný náhled",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                )

                // Rychlý výběr z výchozího náhledu nebo vestavěných obrázků
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            border = if (selectedImageName == "default") BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(width = 96.dp, height = 56.dp)
                                .clickable { selectedImageName = "default" }
                        ) {
                            DefaultCoverPlaceholder()
                        }
                    }
                    items(GameImages.availableImages.toList()) { (name, resId) ->
                        val isSelected = name == selectedImageName
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(width = 96.dp, height = 56.dp)
                                .clickable { selectedImageName = name }
                        ) {
                            Image(
                                painter = painterResource(resId),
                                contentDescription = name,
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        initialGame.copy(
                            title = title.trim(),
                            description = description.trim(),
                            genre = genre.trim(),
                            platform = platform.trim().ifBlank { "PC" },
                            imageName = selectedImageName
                        )
                    )
                },
                enabled = title.isNotBlank() && genre.isNotBlank()
            ) {
                Text("Uložit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Zrušit")
            }
        }
    )
}

@Composable
private fun GameBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onAddClick: () -> Unit,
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

        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            FilledIconButton(
                onClick = onAddClick,
                modifier = Modifier
                    .size(54.dp)
                    .offset(y = (-4).dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Přidat hru",
                    modifier = Modifier.size(28.dp)
                )
            }
        }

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
    onAddClick: () -> Unit,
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
            FilledIconButton(
                onClick = onAddClick,
                modifier = Modifier.size(48.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Přidat hru")
            }
            Spacer(Modifier.height(16.dp))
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