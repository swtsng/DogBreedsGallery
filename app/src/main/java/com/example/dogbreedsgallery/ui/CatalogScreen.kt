package com.example.dogbreedsgallery.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: CatalogUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onBreedClick: (Int) -> Unit,
    onFavorite: (Int) -> Unit,
    onOpenFavorites: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = { Text("Dog Breeds") },
            actions = {
                TextButton(onClick = onOpenFavorites) {
                    Text("Favorites")
                }
            }
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Search breeds") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        if (state.error != null) {
            Text(
                text = state.error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        }

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            if (state.breeds.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when {
                        state.isLoading -> {
                            CircularProgressIndicator()
                        }

                        state.error != null -> {
                            Text("Unable to load breeds")

                            Button(onClick = onRefresh) {
                                Text("Retry")
                            }
                        }

                        else -> {
                            Text("No breeds found")
                        }
                    }
                }
            } else {
                BreedList(
                    breeds = state.breeds,
                    onBreedClick = onBreedClick,
                    onFavorite = onFavorite,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}