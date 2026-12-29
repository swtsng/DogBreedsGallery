package com.example.dogbreedsgallery.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@Composable
fun DogImage(
    url: String,
    description: String,
    modifier: Modifier = Modifier
) {
    var loading by remember(url) {
        mutableStateOf(url.isNotBlank())
    }

    var failed by remember(url) {
        mutableStateOf(url.isBlank())
    }

    Box(
        modifier = modifier.background(
            MaterialTheme.colorScheme.surfaceVariant
        ),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNotBlank()) {
            AsyncImage(
                model = url,
                contentDescription = description,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onLoading = {
                    loading = true
                    failed = false
                },
                onSuccess = {
                    loading = false
                    failed = false
                },
                onError = {
                    loading = false
                    failed = true
                }
            )
        }

        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp)
            )
        }

        if (failed) {
            Text("No image")
        }
    }
}