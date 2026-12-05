package edu.martinez1Adrian.appdummy.screens.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.martinez1Adrian.appdummy.AppDummyApplication
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class FavoritosViewModel(
    private val repository: LibrosRepository
) : ViewModel() {

    // Mismo repositorio que el listado: marcar o quitar un favorito allí se ve aquí al momento
    val uiState: StateFlow<FavoritosUiState> = repository.libros
        .map { libros ->
            val favoritos = libros.filter { it.esFavorito }
            if (favoritos.isEmpty()) FavoritosUiState.Vacio else FavoritosUiState.ConFavoritos(favoritos)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState.Cargando
        )

    fun onToggleFavorito(id: String) {
        repository.alternarFavorito(id)
    }

    fun onToggleLeido(id: String) {
        repository.alternarLeido(id)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                FavoritosViewModel(app.librosRepository)
            }
        }
    }
}
