package edu.martinez1Adrian.appdummy.screens.listado

import edu.martinez1Adrian.appdummy.MainDispatcherRule
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import edu.martinez1Adrian.appdummy.data.repository.librosEstaticos
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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

    private lateinit var repository: LibrosRepository
    private lateinit var viewModel: LibrosViewModel

    @Before
    fun setUp() {
        // Repositorio nuevo en cada test para que los favoritos no se arrastren entre tests
        repository = LibrosRepository()
        viewModel = LibrosViewModel(repository)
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
    fun `tras la carga el estado es Exito con todos los libros`() = runTest {
        // advanceUntilIdle avanza el tiempo virtual: el delay de 1 s del repositorio no se espera de verdad
        advanceUntilIdle()

        val estado = estadoExito()
        assertEquals(librosEstaticos.size, estado.libros.size)
        assertEquals(librosEstaticos.map { it.autor }.distinct(), estado.autores)
    }

    @Test
    fun `la busqueda filtra por titulo sin distinguir mayusculas`() = runTest {
        advanceUntilIdle()

        viewModel.onBusquedaCambiada("1984")

        val estado = estadoExito()
        assertEquals(1, estado.libros.size)
        assertEquals("1984", estado.libros.first().titulo)
        assertEquals("1984", estado.textoBusqueda)
    }

    @Test
    fun `la busqueda sin coincidencias deja la lista vacia`() = runTest {
        advanceUntilIdle()

        viewModel.onBusquedaCambiada("titulo que no existe")

        assertTrue(estadoExito().libros.isEmpty())
    }

    @Test
    fun `seleccionar autor filtra y volver a pulsarlo quita el filtro`() = runTest {
        advanceUntilIdle()
        val autor = librosEstaticos.first().autor

        viewModel.onAutorSeleccionado(autor)
        val filtrado = estadoExito()
        assertEquals(autor, filtrado.autorSeleccionado)
        assertTrue(filtrado.libros.all { it.autor == autor })

        viewModel.onAutorSeleccionado(autor)
        val sinFiltro = estadoExito()
        assertNull(sinFiltro.autorSeleccionado)
        assertEquals(librosEstaticos.size, sinFiltro.libros.size)
    }

    @Test
    fun `marcar favorito actualiza el estado y emite un mensaje`() = runTest {
        advanceUntilIdle()
        // Libro que empieza sin marcar como favorito (en los datos de ejemplo algunos ya lo están)
        val libro = librosEstaticos.first { !it.esFavorito }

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
        advanceUntilIdle()
        val libro = librosEstaticos.first { !it.esFavorito }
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
        advanceUntilIdle()
        val id = librosEstaticos.first { !it.leido }.id

        viewModel.onToggleLeido(id)
        advanceUntilIdle()

        assertTrue(estadoExito().libros.first { it.id == id }.leido)
    }
}
