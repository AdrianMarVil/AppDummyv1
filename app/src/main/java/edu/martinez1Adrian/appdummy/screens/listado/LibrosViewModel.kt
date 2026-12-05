package edu.martinez1Adrian.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.martinez1Adrian.appdummy.AppDummyApplication
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibrosViewModel(
    private val repository: LibrosRepository
) : ViewModel() {

    // Lo que ha elegido el usuario; sólo el ViewModel lo modifica
    private val _busqueda = MutableStateFlow("")
    private val _autorSeleccionado = MutableStateFlow<String?>(null)

    // Sin replay: un evento emitido no se vuelve a entregar al rotar
    private val _eventos = MutableSharedFlow<LibrosEvento>()
    val eventos: SharedFlow<LibrosEvento> = _eventos.asSharedFlow()

    /**
     * combine junta los libros de Room con la búsqueda y el autor: se recalcula cuando cambia
     * cualquiera de los tres. stateIn lo convierte en StateFlow; WhileSubscribed(5_000) deja de
     * escuchar Room 5 s después de que la pantalla desaparezca, pero aguanta una rotación.
     */
    val uiState: StateFlow<LibrosUiState> = combine(
        repository.observarLibros(),
        _busqueda,
        _autorSeleccionado
    ) { libros, busqueda, autor ->
        val filtrados = libros.filter { libro ->
            val coincideTexto = libro.titulo.contains(busqueda.trim(), ignoreCase = true)
            val coincideAutor = autor == null || libro.autor == autor
            coincideTexto && coincideAutor
        }
        LibrosUiState.Exito(
            libros = filtrados,
            autores = libros.map { it.autor }.distinct().sorted(),
            textoBusqueda = busqueda,
            autorSeleccionado = autor
        ) as LibrosUiState
    }
        .catch { emit(LibrosUiState.Error(it.message ?: "Error al leer la biblioteca")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibrosUiState.Cargando
        )

    fun onBusquedaCambiada(texto: String) {
        _busqueda.value = texto
    }

    fun onAutorSeleccionado(autor: String?) {
        _autorSeleccionado.value = if (_autorSeleccionado.value == autor) null else autor
    }

    /** FAB: guarda en Room los libros de ejemplo; los que ya estaban se ignoran. */
    fun cargarLibrosDeEjemplo() {
        viewModelScope.launch {
            repository.insertarIgnorando(repository.getLibros())
        }
    }

    fun onToggleFavorito(id: String) {
        // Las escrituras en Room son suspend: se lanzan en el scope del ViewModel.
        // No hace falta tocar uiState: Room vuelve a emitir y la lista se actualiza sola.
        viewModelScope.launch {
            val libro = repository.obtenerPorId(id) ?: return@launch
            repository.toggleFavorito(id)

            val mensaje = if (libro.esFavorito) {
                "«${libro.titulo}» quitado de favoritos"
            } else {
                "«${libro.titulo}» añadido a favoritos"
            }
            _eventos.emit(LibrosEvento.MostrarMensaje(mensaje))
        }
    }

    fun onToggleLeido(id: String) {
        viewModelScope.launch { repository.toggleLeido(id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                LibrosViewModel(app.container.librosRepository)
            }
        }
    }
}
