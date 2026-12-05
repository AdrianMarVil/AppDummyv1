package edu.martinez1Adrian.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.martinez1Adrian.appdummy.AppDummyApplication
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LibrosViewModel(
    private val repository: LibrosRepository
) : ViewModel() {

    // Backing property: sólo el ViewModel puede modificar el estado
    private val _uiState = MutableStateFlow<LibrosUiState>(LibrosUiState.Cargando)
    val uiState: StateFlow<LibrosUiState> = _uiState.asStateFlow()

    // Sin replay: un evento emitido no se vuelve a entregar al rotar
    private val _eventos = MutableSharedFlow<LibrosEvento>()
    val eventos: SharedFlow<LibrosEvento> = _eventos.asSharedFlow()

    private var todosLosLibros: List<Libro> = emptyList()
    private var textoBusqueda = ""
    private var autorSeleccionado: String? = null
    private var cargaJob: Job? = null

    init {
        cargarLibros()
    }

    fun cargarLibros() {
        cargaJob?.cancel()
        cargaJob = viewModelScope.launch {
            _uiState.value = LibrosUiState.Cargando
            try {
                repository.obtenerLibros()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = LibrosUiState.Error(e.message ?: "No se pudieron cargar los libros")
                return@launch
            }
            // Tras la carga inicial, cualquier cambio del repositorio (favorito, leído) llega aquí
            repository.libros.collect { libros ->
                todosLosLibros = libros
                publicarEstado()
            }
        }
    }

    fun onBusquedaCambiada(texto: String) {
        textoBusqueda = texto
        publicarEstado()
    }

    fun onAutorSeleccionado(autor: String?) {
        autorSeleccionado = if (autorSeleccionado == autor) null else autor
        publicarEstado()
    }

    fun onToggleFavorito(id: String) {
        val libro = todosLosLibros.find { it.id == id } ?: return
        repository.alternarFavorito(id)

        val mensaje = if (libro.esFavorito) {
            "«${libro.titulo}» quitado de favoritos"
        } else {
            "«${libro.titulo}» añadido a favoritos"
        }
        viewModelScope.launch {
            _eventos.emit(LibrosEvento.MostrarMensaje(mensaje))
        }
    }

    fun onToggleLeido(id: String) {
        repository.alternarLeido(id)
    }

    private fun publicarEstado() {
        if (_uiState.value is LibrosUiState.Error) return

        val filtrados = todosLosLibros.filter { libro ->
            val coincideTexto = libro.titulo.contains(textoBusqueda.trim(), ignoreCase = true)
            val coincideAutor = autorSeleccionado == null || libro.autor == autorSeleccionado
            coincideTexto && coincideAutor
        }
        _uiState.value = LibrosUiState.Exito(
            libros = filtrados,
            autores = todosLosLibros.map { it.autor }.distinct(),
            textoBusqueda = textoBusqueda,
            autorSeleccionado = autorSeleccionado
        )
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                LibrosViewModel(app.librosRepository)
            }
        }
    }
}
