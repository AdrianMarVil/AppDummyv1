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
import edu.martinez1Adrian.appdummy.data.repository.ResultadoSincronizacion
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * @param hayConexion el Flow de ObservadorConectividad. Se recibe el Flow y no el observador
 * para que los tests de JVM puedan pasar un MutableStateFlow sin Context de Android.
 */
// debounce es @FlowPreview y flatMapLatest @ExperimentalCoroutinesApi: hay que declararlo
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class LibrosViewModel(
    private val repository: LibrosRepository,
    hayConexion: Flow<Boolean>
) : ViewModel() {

    // Lo que ha elegido el usuario; sólo el ViewModel lo modifica
    private val _busqueda = MutableStateFlow("")
    private val _autorSeleccionado = MutableStateFlow<String?>(null)

    // Sin replay: un evento emitido no se vuelve a entregar al rotar
    private val _eventos = MutableSharedFlow<LibrosEvento>()
    val eventos: SharedFlow<LibrosEvento> = _eventos.asSharedFlow()

    // --- Estado de la sincronización (indicador del pull-to-refresh) ---
    private val _estaSincronizando = MutableStateFlow(false)
    val estaSincronizando: StateFlow<Boolean> = _estaSincronizando.asStateFlow()

    // --- Conectividad: la UI la usa para avisar, NO para elegir de dónde leer ---
    val hayConexion: StateFlow<Boolean> = hayConexion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    // --- Instante de la última sincronización, observado desde Room ---
    val ultimaSincronizacion: StateFlow<Long?> = repository.observarUltimaSincronizacion()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /**
     * La búsqueda se resuelve en SQL (observarPorTitulo), no filtrando en memoria.
     * debounce(300 ms): no se consulta Room en cada pulsación, sólo al dejar de escribir.
     * flatMapLatest: cada texto nuevo cancela la consulta anterior y abre otra; el resultado
     * sigue siendo reactivo (si cambia la tabla, Room vuelve a emitir).
     */
    private val librosBuscados: Flow<List<Libro>> = _busqueda
        .debounce(300.milliseconds)
        .map { it.trim() }
        .distinctUntilChanged()
        .flatMapLatest { texto ->
            if (texto.isBlank()) repository.observarLibros()
            else repository.observarPorTitulo(texto)
        }

    /**
     * combine junta el resultado de la consulta con el texto escrito y el autor elegido.
     * El texto entra sin debounce para que el campo de búsqueda se actualice al instante.
     * Los autores de los chips salen de toda la biblioteca, no sólo de lo buscado.
     * stateIn lo convierte en StateFlow; WhileSubscribed(5_000) aguanta una rotación.
     */
    val uiState: StateFlow<LibrosUiState> = combine(
        repository.observarLibros(),
        librosBuscados,
        _busqueda,
        _autorSeleccionado
    ) { todos, buscados, busqueda, autor ->
        LibrosUiState.Exito(
            // El filtro por autor es sobre lo que ya ha devuelto la consulta SQL
            libros = buscados.filter { autor == null || it.autor == autor },
            autores = todos.map { it.autor }.distinct().sorted(),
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

    init {
        // Sincronización silenciosa al abrir: sólo los libros caducados
        sincronizar(forzar = false)
    }

    fun onBusquedaCambiada(texto: String) {
        _busqueda.value = texto
    }

    fun onAutorSeleccionado(autor: String?) {
        _autorSeleccionado.value = if (_autorSeleccionado.value == autor) null else autor
    }

    /** Icono de la barra: guarda en Room los libros de ejemplo; los que ya estaban se ignoran. */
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

    // --- Sincronización ---

    fun sincronizar(forzar: Boolean = true) {
        // Evita lanzar dos sincronizaciones a la vez si se arrastra la lista otra vez
        if (_estaSincronizando.value) return

        viewModelScope.launch {
            if (!hayConexion.value) {
                _eventos.emit(LibrosEvento.MostrarMensaje("Sin conexión: se muestran los datos guardados."))
                return@launch
            }

            _estaSincronizando.value = true
            try {
                val resultado = repository.sincronizarBiblioteca(forzar)
                // La sincronización automática del init sólo avisa si ha hecho algo
                if (forzar || resultado.comprobados > 0 || resultado.haFallado) {
                    _eventos.emit(LibrosEvento.MostrarMensaje(mensajeDe(resultado)))
                }
            } finally {
                // finally: el indicador se apaga aunque haya una excepción
                _estaSincronizando.value = false
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                LibrosViewModel(
                    repository = app.container.librosRepository,
                    hayConexion = app.container.observadorConectividad.hayConexion
                )
            }
        }
    }
}

/** Texto del Snackbar con el resumen. Función pura: se prueba sin emulador. */
internal fun mensajeDe(resultado: ResultadoSincronizacion): String = when {
    resultado.haFallado -> resultado.error ?: "No se ha podido sincronizar."
    resultado.comprobados == 0 -> "La biblioteca ya está actualizada."
    resultado.actualizados == 0 -> "Comprobados ${resultado.comprobados} libros, sin cambios."
    else -> "Actualizados ${resultado.actualizados} de ${resultado.comprobados} libros."
}
