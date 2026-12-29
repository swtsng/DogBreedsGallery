package com.example.dogbreedsgallery

import android.content.Context
import androidx.room.Room
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.data.local.DogDatabase
import com.example.dogbreedsgallery.data.local.LocalDataSource
import com.example.dogbreedsgallery.data.remote.RemoteDataSource

object AppDependencies {

    @Volatile
    private var repository: BreedRepository? = null

    fun getRepository(context: Context): BreedRepository {
        return repository ?: synchronized(this) {
            repository ?: createRepository(context)
                .also { repository = it }
        }
    }

    private fun createRepository(
        context: Context
    ): BreedRepository {

        val database = Room.databaseBuilder(
            context.applicationContext,
            DogDatabase::class.java,
            "dog_breeds.db"
        ).build()

        return BreedRepository(
            local = LocalDataSource(database),
            remote = RemoteDataSource()
        )
    }
}