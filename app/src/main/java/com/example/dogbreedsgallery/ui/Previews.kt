package com.example.dogbreedsgallery.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme

@Preview(showBackground = true)
@Composable
fun CatalogPreview() {

    val sampleBreeds = listOf(
        BreedEntity(
            id = 1,
            name = "Beagle",
            temperament = "Gentle, intelligent, friendly",
            origin = "England",
            lifeSpan = "13-16 years",
            description = "A small hunting dog",
            imageUrl = "",
            isFavorite = true
        ),
        BreedEntity(
            id = 2,
            name = "Golden Retriever",
            temperament = "Friendly, reliable",
            origin = "Scotland",
            lifeSpan = "10-12 years",
            description = "A friendly family dog",
            imageUrl = ""
        )
    )

    DogBreedsGalleryTheme {
        CatalogScreen(
            state = CatalogUiState(
                breeds = sampleBreeds,
                isLoading = false
            ),
            query = "",
            onQueryChange = {},
            onRefresh = {},
            onBreedClick = {},
            onFavorite = {},
            onOpenFavorites = {}
        )
    }
}