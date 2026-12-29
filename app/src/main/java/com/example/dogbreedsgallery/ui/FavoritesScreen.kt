package com.example.dogbreedsgallery.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.dogbreedsgallery.data.local.BreedEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    breeds: List<BreedEntity>,
    onBack: () -> Unit,
    onBreedClick: (Int) -> Unit,
    onFavorite: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = { Text("Favorites") },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text("Back")
                }
            }
        )

        if (breeds.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No favorite breeds yet")
            }
        } else {
            BreedList(
                breeds = breeds,
                onBreedClick = onBreedClick,
                onFavorite = onFavorite,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}