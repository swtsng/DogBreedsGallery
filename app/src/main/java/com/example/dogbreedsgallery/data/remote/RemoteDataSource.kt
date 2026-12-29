package com.example.dogbreedsgallery.data.remote

import com.example.dogbreedsgallery.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class RemoteDataSource {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
                .newBuilder()
                .addHeader("x-api-key", BuildConfig.DOG_API_KEY)
                .build()

            chain.proceed(request)
        }
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val api = Retrofit.Builder()
        .baseUrl("https://api.thedogapi.com/v1/")
        .client(client)
        .addConverterFactory(
            MoshiConverterFactory.create(moshi)
        )
        .build()
        .create(DogApi::class.java)

    suspend fun getBreeds(): List<BreedDto> {
        return api.getBreeds()
    }

    suspend fun getPhotos(breedId: Int): List<String> {
        return api.getBreedImages(breedId)
            .mapNotNull { it.url }
            .distinct()
    }
}