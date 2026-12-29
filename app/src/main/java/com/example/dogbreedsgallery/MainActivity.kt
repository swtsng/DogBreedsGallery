package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreedsgallery.ui.*
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import kotlinx.coroutines.flow.collect

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val repository =
            AppDependencies.getRepository(applicationContext)

        setContent {
            DogBreedsGalleryTheme {

                val vm: DogViewModel = viewModel(
                    factory = DogViewModel.Factory(repository)
                )

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    MainScreen(vm)
                }
            }
        }
    }
}

@Composable
fun MainScreen(vm: DogViewModel) {

    val backStack = rememberNavBackStack(CatalogRoute)

    val state by vm.uiState.collectAsStateWithLifecycle()

    val query by vm.query.collectAsStateWithLifecycle()

    val favorites by vm.favorites.collectAsStateWithLifecycle()

    val goBack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(vm) {
        vm.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavDisplay(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),

            backStack = backStack,

            onBack = { goBack() },

            entryProvider = entryProvider {

                entry<CatalogRoute> {
                    CatalogScreen(
                        state = state,
                        query = query,
                        onQueryChange = vm::updateQuery,
                        onRefresh = vm::refresh,
                        onBreedClick = { id ->
                            backStack.add(DetailsRoute(id))
                        },
                        onFavorite = vm::toggleFavorite,
                        onOpenFavorites = {
                            backStack.add(FavoritesRoute)
                        }
                    )
                }

                entry<DetailsRoute> { route ->

                    val breedFlow = remember(route.breedId) {
                        vm.observeBreed(route.breedId)
                    }

                    val photosFlow = remember(route.breedId) {
                        vm.observePhotos(route.breedId)
                    }

                    val breed by breedFlow
                        .collectAsStateWithLifecycle(
                            initialValue = null
                        )

                    val photos by photosFlow
                        .collectAsStateWithLifecycle(
                            initialValue = emptyList()
                        )

                    LaunchedEffect(route.breedId) {
                        vm.loadPhotos(route.breedId)
                    }

                    DetailsScreen(
                        breed = breed,
                        photos = photos.map { it.imageUrl },
                        onBack = goBack,
                        onFavorite = {
                            vm.toggleFavorite(route.breedId)
                        }
                    )
                }

                entry<FavoritesRoute> {
                    FavoritesScreen(
                        breeds = favorites,
                        onBack = goBack,
                        onBreedClick = { id ->
                            backStack.add(DetailsRoute(id))
                        },
                        onFavorite = vm::toggleFavorite
                    )
                }
            }
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}