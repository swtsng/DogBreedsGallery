package com.example.dogbreedsgallery.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.dogbreedsgallery.data.local.BreedEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    breed: BreedEntity?,
    photos: List<String>,
    onBack: () -> Unit,
    onFavorite: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text(breed?.name ?: "Breed details")
            },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text("Back")
                }
            }
        )

        if (breed == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            return
        }

        val images = (
                listOf(breed.imageUrl) + photos
                ).filter {
                it.isNotBlank()
            }.distinct()

        val pagerState = rememberPagerState {
            images.size
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (images.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->

                    DogImage(
                        url = images[page],
                        description = breed.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Text(
                    text = "${pagerState.currentPage + 1} / ${images.size}",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(8.dp)
                )
            } else {
                DogImage(
                    url = "",
                    description = breed.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                )
            }

            Text(
                text = breed.name,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(16.dp))

            BreedInfo("Origin", breed.origin)
            BreedInfo("Life span", breed.lifeSpan)
            BreedInfo("Temperament", breed.temperament)
            BreedInfo("Description", breed.description)

            Button(
                onClick = onFavorite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (breed.isFavorite)
                        "Remove from favorites"
                    else
                        "Add to favorites"
                )
            }
        }
    }
}

@Composable
private fun BreedInfo(
    title: String,
    value: String?
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium
    )

    Text(
        text = value?.takeIf { it.isNotBlank() }
            ?: "Not specified",
        style = MaterialTheme.typography.bodyMedium
    )

    Spacer(Modifier.height(16.dp))
}