package com.example.dogbreedsgallery.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.data.local.BreedEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CatalogUiState(
    val breeds: List<BreedEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class DogViewModel(
    private val repository: BreedRepository
) : ViewModel() {

    private val isLoading = MutableStateFlow(true)

    private val error = MutableStateFlow<String?>(null)

    private val _query = MutableStateFlow("")

    private val _events = MutableSharedFlow<String>()

    val events = _events.asSharedFlow()

    val query = _query.asStateFlow()

    fun updateQuery(value: String) {
        _query.value = value
    }

    val uiState = combine(
        repository.breeds,
        isLoading,
        error,
        _query
    ) { breeds, loading, message, search ->

        CatalogUiState(
            breeds = filterBreeds(breeds, search),
            isLoading = loading,
            error = message
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogUiState()
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null

            try {
                repository.refreshBreeds()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("DogAPI", "Loading failed", e)

                error.value =
                    "Loading failed: ${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }

    val favorites = repository.observeFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleFavorite(id: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
            _events.emit("Favorites updated")
        }
    }

    fun observeBreed(id: Int) =
        repository.observeBreed(id)

    fun observePhotos(id: Int) =
        repository.observePhotos(id)

    fun loadPhotos(id: Int) {
        viewModelScope.launch {
            try {
                repository.refreshPhotos(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // При отсутствии сети остаются
                // ранее сохраненные фотографии.
            }
        }
    }

    class Factory(
        private val repository: BreedRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            return DogViewModel(repository) as T
        }
    }
}