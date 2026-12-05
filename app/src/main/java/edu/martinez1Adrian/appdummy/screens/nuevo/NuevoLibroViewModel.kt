package edu.martinez1Adrian.appdummy.screens.nuevo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.martinez1Adrian.appdummy.AppDummyApplication
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import edu.martinez1Adrian.appdummy.utils.Isbn
import edu.martinez1Adrian.appdummy.utils.OpenLibrary
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
class NuevoLibroViewModel(
    private val repository: LibrosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NuevoLibroUiState())
    val uiState: StateFlow<NuevoLibroUiState> = _uiState.asStateFlow()

    // Lo que el usuario va escribiendo en el título
    private val consultaTitulo = MutableStateFlow("")

    init {
        viewModelScope.launch {
            consultaTitulo
                // Espera 500 ms sin teclear antes de buscar: no se lanza una petición por tecla
                .debounce(500.milliseconds)
                // Si el texto no ha cambiado (p. ej. borrar y volver a escribir la letra), no repite
                .distinctUntilChanged()
                // Con menos de 3 letras los resultados no sirven
                .filter { it.length >= 3 }
                // Si llega otra consulta mientras se busca, cancela la anterior
                .collectLatest { buscarSugerencias(it) }
        }
    }

    fun onTituloCambiado(titulo: String) {
        // Si se edita el título, ya no es el libro de la sugerencia elegida
        _uiState.update { it.copy(titulo = titulo, idOpenLibrary = null) }
        consultaTitulo.value = titulo.trim()
    }

    fun onAutorCambiado(autor: String) {
        _uiState.update { it.copy(autor = autor) }
    }

    fun onYearCambiado(year: String) {
        _uiState.update { it.copy(year = year.filter { c -> c.isDigit() }.take(4)) }
    }

    fun onIsbnCambiado(isbn: String) {
        _uiState.update { it.copy(isbn = Isbn.normalizar(isbn).take(13)) }
    }

    private suspend fun buscarSugerencias(titulo: String) {
        _uiState.update { it.copy(buscando = true) }
        repository.buscarEnApiPorTitulo(titulo)
            .onSuccess { libros -> _uiState.update { it.copy(sugerencias = libros) } }
            .onFailure { error -> _uiState.update { it.copy(mensaje = error.message) } }
        _uiState.update { it.copy(buscando = false) }
    }

    /** Rellena el formulario con la sugerencia elegida (no cambia consultaTitulo: no vuelve a buscar). */
    fun onSugerenciaSeleccionada(libro: Libro) {
        _uiState.update { rellenarCon(it, libro) }
    }

    fun buscarPorIsbn() {
        val isbn = _uiState.value.isbn
        if (!Isbn.esValido13(isbn)) {
            _uiState.update { it.copy(mensaje = "El ISBN-13 no es válido.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(buscando = true) }
            repository.buscarEnApiPorIsbn(isbn)
                .onSuccess { libro ->
                    _uiState.update {
                        if (libro == null) it.copy(mensaje = "Sin resultados para el ISBN $isbn.")
                        else rellenarCon(it, libro)
                    }
                }
                .onFailure { error -> _uiState.update { it.copy(mensaje = error.message) } }
            _uiState.update { it.copy(buscando = false) }
        }
    }

    private fun rellenarCon(estado: NuevoLibroUiState, libro: Libro) = estado.copy(
        titulo = libro.titulo,
        autor = libro.autor,
        year = libro.year?.toString().orEmpty(),
        isbn = libro.isbn,
        cover = libro.cover,
        idOpenLibrary = libro.id,
        sugerencias = emptyList()
    )

    fun guardar() {
        val estado = _uiState.value
        if (!estado.puedeGuardar) return
        viewModelScope.launch {
            val libro = Libro(
                // Libro de Open Library: su clave. Escrito a mano: una clave local única
                id = estado.idOpenLibrary ?: "/local/${UUID.randomUUID()}",
                titulo = estado.titulo.trim(),
                autor = estado.autor.trim(),
                year = estado.year.toIntOrNull(),
                isbn = estado.isbn,
                cover = estado.cover ?: OpenLibrary.urlCaratulaPorIsbn(estado.isbn)
            )
            repository.guardarLibro(libro)
            _uiState.update { it.copy(guardado = true) }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                NuevoLibroViewModel(app.container.librosRepository)
            }
        }
    }
}
