package com.example.dogbreedsgallery.ui

import com.example.dogbreedsgallery.data.local.BreedEntity

fun filterBreeds(
    breeds: List<BreedEntity>,
    query: String
): List<BreedEntity> {

    return breeds.filter {
        it.name.contains(
            query.trim(),
            ignoreCase = true
        )
    }
}