package com.example.dogbreedsgallery.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object CatalogRoute : NavKey

@Serializable
data class DetailsRoute(
    val breedId: Int
) : NavKey

@Serializable
data object FavoritesRoute : NavKey