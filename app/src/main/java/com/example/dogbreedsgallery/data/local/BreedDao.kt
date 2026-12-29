package com.example.dogbreedsgallery.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedDao {

    @Query("SELECT * FROM breeds ORDER BY name")
    fun observeBreeds(): Flow<List<BreedEntity>>

    @Query("SELECT * FROM breeds WHERE isFavorite = 1 ORDER BY name")
    fun observeFavorites(): Flow<List<BreedEntity>>

    @Query("SELECT * FROM breeds WHERE id = :id")
    fun observeBreed(id: Int): Flow<BreedEntity?>

    @Query("SELECT id FROM breeds WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<Int>

    @Upsert
    suspend fun upsertBreeds(breeds: List<BreedEntity>)

    @Query("UPDATE breeds SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int)

    @Query("SELECT * FROM breed_photos WHERE breedId = :breedId")
    fun observePhotos(breedId: Int): Flow<List<BreedPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotos(photos: List<BreedPhotoEntity>)

    @Query("DELETE FROM breed_photos WHERE breedId = :breedId")
    suspend fun deletePhotos(breedId: Int)
}