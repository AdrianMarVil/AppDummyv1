package edu.martinez1Adrian.appdummy.screens.listado

import edu.martinez1Adrian.appdummy.MainDispatcherRule
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.data.FakeLocalDataSource
import edu.martinez1Adrian.appdummy.data.FakeRemoteDataSource
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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

    @Before
    fun setUp() {
        // Repositorio y "base de datos" nuevos en cada test para que los cambios no se arrastren
        viewModel = LibrosViewModel(LibrosRepository(FakeLocalDataSource(), FakeRemoteDataSource()))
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
        viewModel = LibrosViewModel(LibrosRepository(FakeLocalDataSource(iniciales = emptyList()), FakeRemoteDataSource()))
        escucharEstado()
        advanceUntilIdle()
        assertTrue(estadoExito().libros.isEmpty())

        viewModel.cargarLibrosDeEjemplo()
        viewModel.cargarLibrosDeEjemplo()
        advanceUntilIdle()

        assertEquals(librosIniciales.size, estadoExito().libros.size)
    }
}
