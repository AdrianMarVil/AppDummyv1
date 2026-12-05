package edu.martinez1Adrian.appdummy.screens.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import edu.martinez1Adrian.appdummy.AppDummyApplication
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import edu.martinez1Adrian.appdummy.navegacion.Detalle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetalleViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: LibrosRepository
) : ViewModel() {

    // Navigation guarda los argumentos de la ruta en el SavedStateHandle:
    // el ViewModel lee el id sin que la pantalla se lo pase
    private val libroId: String = savedStateHandle.toRoute<Detalle>().id

    // Observa sólo esta fila de Room (observarPorId): si se marca favorito aquí o en el listado,
    // Room vuelve a emitir y el detalle se actualiza solo
    val uiState: StateFlow<DetalleUiState> = repository.observarPorId(libroId)
        .map { libro ->
            libro?.let { DetalleUiState.Exito(it) } ?: DetalleUiState.NoEncontrado
        }
        .stateIn(
            scope = viewModelScope,
            // Deja de escuchar 5 s después de que la pantalla desaparezca (sobrevive a la rotación)
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetalleUiState.Cargando
        )

    fun onToggleFavorito() {
        viewModelScope.launch { repository.toggleFavorito(libroId) }
    }

    fun onToggleLeido() {
        viewModelScope.launch { repository.toggleLeido(libroId) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                DetalleViewModel(createSavedStateHandle(), app.container.librosRepository)
            }
        }
    }
}
