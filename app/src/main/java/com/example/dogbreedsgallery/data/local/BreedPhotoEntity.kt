package com.example.dogbreedsgallery.data.local

import androidx.room.Entity

@Entity(
    tableName = "breed_photos",
    primaryKeys = ["breedId", "imageUrl"]
)
data class BreedPhotoEntity(
    val breedId: Int,
    val imageUrl: String
)