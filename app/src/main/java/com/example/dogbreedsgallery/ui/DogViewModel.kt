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

    val uiState = combine(
        repository.breeds,
        isLoading,
        error
    ) { breeds, loading, message ->

        CatalogUiState(
            breeds = breeds,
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
                error.value =
                    "No internet connection. Showing cached data."
            } finally {
                isLoading.value = false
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