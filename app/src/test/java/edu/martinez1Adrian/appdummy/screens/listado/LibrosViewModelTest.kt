package edu.martinez1Adrian.appdummy.screens.listado

import edu.martinez1Adrian.appdummy.MainDispatcherRule
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.data.FakeLocalDataSource
import edu.martinez1Adrian.appdummy.data.FakeRemoteDataSource
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import edu.martinez1Adrian.appdummy.data.repository.ResultadoSincronizacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibrosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: LibrosViewModel
    private lateinit var remoto: FakeRemoteDataSource
    private lateinit var local: FakeLocalDataSource

    // Libros ya sincronizados: la sincronización automática del init no tiene nada que hacer
    private val librosAlDia = librosIniciales.map { it.copy(actualizadoEn = Long.MAX_VALUE) }

    private fun crearViewModel(
        iniciales: List<Libro> = librosAlDia,
        librosRemotos: List<Libro> = emptyList(),
        conexion: Boolean = true
    ): LibrosViewModel {
        remoto = FakeRemoteDataSource(librosRemotos = librosRemotos)
        local = FakeLocalDataSource(iniciales)
        return LibrosViewModel(
            LibrosRepository(local, remoto),
            hayConexion = MutableStateFlow(conexion)
        )
    }

    @Before
    fun setUp() {
        // Repositorio y "base de datos" nuevos en cada test para que los cambios no se arrastren
        viewModel = crearViewModel()
    }

    private fun TestScope.escucharEventos(): List<LibrosEvento> {
        val eventos = mutableListOf<LibrosEvento>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.eventos.collect { eventos.add(it) }
        }
        return eventos
    }

    // uiState usa WhileSubscribed: hasta que alguien lo escucha no se suscribe a Room
    private fun TestScope.escucharEstado() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    private fun estadoExito(): LibrosUiState.Exito {
        val estado = viewModel.uiState.value
        assertTrue("Se esperaba Exito pero era $estado", estado is LibrosUiState.Exito)
        return estado as LibrosUiState.Exito
    }

    @Test
    fun `al crearse el estado inicial es Cargando`() = runTest {
        assertEquals(LibrosUiState.Cargando, viewModel.uiState.value)
    }

    @Test
    fun `al observarlo el estado es Exito con todos los libros`() = runTest {
        escucharEstado()
        advanceUntilIdle()

        val estado = estadoExito()
        assertEquals(librosIniciales.size, estado.libros.size)
        assertEquals(librosIniciales.map { it.autor }.distinct().sorted(), estado.autores)
    }

    @Test
    fun `la busqueda filtra por titulo sin distinguir mayusculas`() = runTest {
        escucharEstado()
        viewModel.onBusquedaCambiada("fahrenheit")
        advanceUntilIdle()

        val estado = estadoExito()
        assertEquals(1, estado.libros.size)
        assertEquals("Fahrenheit 451", estado.libros.first().titulo)
        assertEquals("fahrenheit", estado.textoBusqueda)
    }

    @Test
    fun `la busqueda sin coincidencias deja la lista vacia`() = runTest {
        escucharEstado()
        viewModel.onBusquedaCambiada("titulo que no existe")
        advanceUntilIdle()

        assertTrue(estadoExito().libros.isEmpty())
    }

    @Test
    fun `seleccionar autor filtra y volver a pulsarlo quita el filtro`() = runTest {
        escucharEstado()
        val autor = librosIniciales.first().autor

        viewModel.onAutorSeleccionado(autor)
        advanceUntilIdle()
        val filtrado = estadoExito()
        assertEquals(autor, filtrado.autorSeleccionado)
        assertTrue(filtrado.libros.all { it.autor == autor })

        viewModel.onAutorSeleccionado(autor)
        advanceUntilIdle()
        val sinFiltro = estadoExito()
        assertNull(sinFiltro.autorSeleccionado)
        assertEquals(librosIniciales.size, sinFiltro.libros.size)
    }

    @Test
    fun `marcar favorito actualiza el estado y emite un mensaje`() = runTest {
        escucharEstado()
        // Libro que empieza sin marcar como favorito (en los datos de ejemplo algunos ya lo están)
        val libro = librosIniciales.first { !it.esFavorito }

        // Se empieza a escuchar ANTES de emitir: un SharedFlow sin replay no guarda eventos pasados
        val eventos = mutableListOf<LibrosEvento>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.eventos.collect { eventos.add(it) }
        }

        viewModel.onToggleFavorito(libro.id)
        advanceUntilIdle()

        assertTrue(estadoExito().libros.first { it.id == libro.id }.esFavorito)
        assertEquals(
            listOf(LibrosEvento.MostrarMensaje("«${libro.titulo}» añadido a favoritos")),
            eventos
        )
    }

    @Test
    fun `desmarcar favorito emite el mensaje de quitado`() = runTest {
        escucharEstado()
        val libro = librosIniciales.first { !it.esFavorito }
        viewModel.onToggleFavorito(libro.id)
        advanceUntilIdle()

        val eventos = mutableListOf<LibrosEvento>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.eventos.collect { eventos.add(it) }
        }

        viewModel.onToggleFavorito(libro.id)
        advanceUntilIdle()

        assertTrue(!estadoExito().libros.first { it.id == libro.id }.esFavorito)
        assertEquals(
            listOf(LibrosEvento.MostrarMensaje("«${libro.titulo}» quitado de favoritos")),
            eventos
        )
    }

    @Test
    fun `marcar leido se refleja en el estado`() = runTest {
        escucharEstado()
        val id = librosIniciales.first { !it.leido }.id

        viewModel.onToggleLeido(id)
        advanceUntilIdle()

        assertTrue(estadoExito().libros.first { it.id == id }.leido)
    }

    @Test
    fun `el FAB carga los libros de ejemplo en una biblioteca vacia sin duplicarlos`() = runTest {
        viewModel = crearViewModel(iniciales = emptyList())
        escucharEstado()
        advanceUntilIdle()
        assertTrue(estadoExito().libros.isEmpty())

        viewModel.cargarLibrosDeEjemplo()
        viewModel.cargarLibrosDeEjemplo()
        advanceUntilIdle()

        assertEquals(librosIniciales.size, estadoExito().libros.size)
    }

    @Test
    fun `escribir rapido abre una sola consulta SQL tras 300 ms`() = runTest {
        escucharEstado()
        advanceUntilIdle()

        "Fahrenheit".forEachIndexed { i, _ ->
            viewModel.onBusquedaCambiada("Fahrenheit".take(i + 1))
            advanceTimeBy(100) // menos de 300 ms entre teclas
        }
        // El campo de texto se actualiza al momento, pero aún no se ha consultado Room
        assertEquals("Fahrenheit", estadoExito().textoBusqueda)
        assertEquals(0, local.consultasPorTitulo)

        advanceUntilIdle()

        assertEquals(1, local.consultasPorTitulo)
        assertEquals("Fahrenheit 451", estadoExito().libros.single().titulo)
    }

    // --- Sincronización (T6) ---

    @Test
    fun `al abrir se sincronizan los caducados y se avisa con el resumen`() = runTest {
        // Un libro nunca sincronizado (actualizadoEn = 0) que Open Library sí conoce
        val pendiente = librosIniciales.first { it.esFavorito }
        val datosRemotos = pendiente.copy(id = "/works/OL1W", titulo = "Título corregido", esFavorito = false)
        viewModel = crearViewModel(iniciales = listOf(pendiente), librosRemotos = listOf(datosRemotos))
        escucharEstado()
        val eventos = escucharEventos()

        advanceUntilIdle()

        val libro = estadoExito().libros.single()
        assertEquals("Título corregido", libro.titulo)
        assertEquals(pendiente.id, libro.id)
        assertTrue(libro.esFavorito)
        assertEquals(listOf(LibrosEvento.MostrarMensaje("Actualizados 1 de 1 libros.")), eventos)
        assertFalse(viewModel.estaSincronizando.value)
    }

    @Test
    fun `al abrir con todo al dia no se muestra ningun mensaje`() = runTest {
        val eventos = escucharEventos()
        advanceUntilIdle()

        assertTrue(eventos.isEmpty())
        assertEquals(0, remoto.busquedasPorIsbn)
    }

    @Test
    fun `sin conexion no se llama a la red, se avisa y la lista sigue visible`() = runTest {
        // Libros al día: así la sincronización automática del init no interviene
        viewModel = crearViewModel(conexion = false)
        escucharEstado()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.hayConexion.collect {} }
        val eventos = escucharEventos()
        advanceUntilIdle() // que hayConexion ya valga false, como cuando la pantalla lo observa

        viewModel.sincronizar(forzar = true)
        advanceUntilIdle()

        assertEquals(0, remoto.busquedasPorIsbn)
        assertTrue(eventos.contains(LibrosEvento.MostrarMensaje("Sin conexión: se muestran los datos guardados.")))
        assertEquals(librosIniciales.size, estadoExito().libros.size)
    }

    @Test
    fun `mensajeDe cubre los cuatro casos`() {
        assertEquals("Sin conexión", mensajeDe(ResultadoSincronizacion(error = "Sin conexión")))
        assertEquals("La biblioteca ya está actualizada.", mensajeDe(ResultadoSincronizacion()))
        assertEquals(
            "Comprobados 3 libros, sin cambios.",
            mensajeDe(ResultadoSincronizacion(sinCambios = 3))
        )
        assertEquals(
            "Actualizados 2 de 5 libros.",
            mensajeDe(ResultadoSincronizacion(actualizados = 2, sinCambios = 3))
        )
    }
}
