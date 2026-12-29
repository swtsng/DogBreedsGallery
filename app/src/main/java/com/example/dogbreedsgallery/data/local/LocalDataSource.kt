package com.example.dogbreedsgallery.data.local

import androidx.room.withTransaction

class LocalDataSource(
    private val database: DogDatabase
) {
    private val dao = database.breedDao()

    fun observeBreeds() = dao.observeBreeds()

    fun observeFavorites() = dao.observeFavorites()

    fun observeBreed(id: Int) = dao.observeBreed(id)

    fun observePhotos(id: Int) = dao.observePhotos(id)

    suspend fun toggleFavorite(id: Int) {
        dao.toggleFavorite(id)
    }

    suspend fun saveBreeds(breeds: List<BreedEntity>) {
        database.withTransaction {
            val favoriteIds = dao.getFavoriteIds().toSet()

            dao.upsertBreeds(
                breeds.map {
                    it.copy(
                        isFavorite = it.id in favoriteIds
                    )
                }
            )
        }
    }

    suspend fun savePhotos(
        breedId: Int,
        urls: List<String>
    ) {
        database.withTransaction {
            dao.deletePhotos(breedId)

            dao.insertPhotos(
                urls.map {
                    BreedPhotoEntity(breedId, it)
                }
            )
        }
    }
}