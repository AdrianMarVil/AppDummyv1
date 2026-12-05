package edu.martinez1Adrian.appdummy.screens.nuevo

import edu.martinez1Adrian.appdummy.MainDispatcherRule
import edu.martinez1Adrian.appdummy.data.FakeLocalDataSource
import edu.martinez1Adrian.appdummy.data.FakeRemoteDataSource
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NuevoLibroViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var local: FakeLocalDataSource
    private lateinit var remoto: FakeRemoteDataSource
    private lateinit var repository: LibrosRepository
    private lateinit var viewModel: NuevoLibroViewModel

    @Before
    fun setUp() {
        local = FakeLocalDataSource(iniciales = emptyList())
        remoto = FakeRemoteDataSource(librosRemotos = librosIniciales)
        repository = LibrosRepository(local, remoto)
        viewModel = NuevoLibroViewModel(repository)
    }

    @Test
    fun `escribir rapido sólo lanza una busqueda tras 500 ms`() = runTest {
        "Fahrenheit".forEachIndexed { i, _ ->
            viewModel.onTituloCambiado("Fahrenheit".take(i + 1))
            advanceTimeBy(100) // menos de 500 ms entre teclas
        }
        assertEquals(0, remoto.busquedasPorTitulo)

        advanceUntilIdle()

        assertEquals(1, remoto.busquedasPorTitulo)
        assertEquals("Fahrenheit 451", viewModel.uiState.value.sugerencias.single().titulo)
    }

    @Test
    fun `con menos de 3 letras no se busca`() = runTest {
        viewModel.onTituloCambiado("Fa")
        advanceUntilIdle()

        assertEquals(0, remoto.busquedasPorTitulo)
    }

    @Test
    fun `el ISBN se normaliza y uno no valido impide guardar`() = runTest {
        viewModel.onTituloCambiado("Un libro")
        viewModel.onAutorCambiado("Alguien")
        viewModel.onIsbnCambiado("978-0451-52493-6")

        assertEquals("9780451524936", viewModel.uiState.value.isbn)
        assertFalse(viewModel.uiState.value.puedeGuardar)

        viewModel.onIsbnCambiado("978-0451-52493-5")
        assertTrue(viewModel.uiState.value.puedeGuardar)
    }

    @Test
    fun `guardar sin titulo o sin autor no esta permitido`() = runTest {
        viewModel.onTituloCambiado("Sólo título")
        assertFalse(viewModel.uiState.value.puedeGuardar)
    }

    @Test
    fun `elegir una sugerencia y guardar la deja en Room con la clave de Open Library`() = runTest {
        val sugerencia = librosIniciales.first()
        viewModel.onSugerenciaSeleccionada(sugerencia)
        viewModel.guardar()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.guardado)
        assertNotNull(repository.observarPorId(sugerencia.id).first())
    }
}
