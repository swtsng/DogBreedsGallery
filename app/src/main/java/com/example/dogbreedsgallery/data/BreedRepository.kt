package com.example.dogbreedsgallery.data

import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.data.local.LocalDataSource
import com.example.dogbreedsgallery.data.remote.BreedDto
import com.example.dogbreedsgallery.data.remote.RemoteDataSource

fun BreedDto.toEntity(): BreedEntity {
    return BreedEntity(
        id = id,
        name = name,
        temperament = temperament ?: "Not specified",
        origin = origin,
        lifeSpan = lifeSpan ?: "Not specified",
        description = description ?: bredFor,
        imageUrl = image?.url
            ?: referenceImageId?.let {
                "https://cdn2.thedogapi.com/images/$it.jpg"
            }
            ?: ""
    )
}

class BreedRepository(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) {
    val breeds = local.observeBreeds()

    suspend fun refreshBreeds() {
        val breeds = remote.getBreeds()
            .map { it.toEntity() }

        if (breeds.isNotEmpty()) {
            local.saveBreeds(breeds)
        }
    }

    fun observeBreed(id: Int) = local.observeBreed(id)

    fun observeFavorites() = local.observeFavorites()

    suspend fun toggleFavorite(id: Int) {
        local.toggleFavorite(id)
    }

    fun observePhotos(id: Int) = local.observePhotos(id)

    suspend fun refreshPhotos(id: Int) {
        val photos = remote.getPhotos(id)

        if (photos.isNotEmpty()) {
            local.savePhotos(id, photos)
        }
    }
}