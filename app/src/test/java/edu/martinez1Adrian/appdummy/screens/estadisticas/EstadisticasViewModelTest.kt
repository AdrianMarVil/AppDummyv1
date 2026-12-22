package edu.martinez1Adrian.appdummy.screens.estadisticas

import edu.martinez1Adrian.appdummy.MainDispatcherRule
import edu.martinez1Adrian.appdummy.data.FakeLocalDataSource
import edu.martinez1Adrian.appdummy.data.FakeRemoteDataSource
import edu.martinez1Adrian.appdummy.data.model.RecuentoPorGrupo
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EstadisticasViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun crearRepositorio(local: FakeLocalDataSource = FakeLocalDataSource()) =
        LibrosRepository(local, FakeRemoteDataSource())

    // WhileSubscribed sólo calcula el estado si alguien lo está escuchando
    private fun TestScope.escuchar(viewModel: EstadisticasViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    @Test
    fun `por defecto agrupa por decada`() = runTest {
        val viewModel = EstadisticasViewModel(crearRepositorio())
        escuchar(viewModel)
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals(Agrupacion.DECADA, estado.agrupacion)
        assertEquals(
            listOf(
                RecuentoPorGrupo("1940s", 1),
                RecuentoPorGrupo("1950s", 2),
                RecuentoPorGrupo("1960s", 1),
                RecuentoPorGrupo("1980s", 1)
            ),
            estado.datos
        )
        assertFalse(estado.vacio)
    }

    @Test
    fun `al cambiar de agrupacion muestra los recuentos por estado`() = runTest {
        val viewModel = EstadisticasViewModel(crearRepositorio())
        escuchar(viewModel)

        viewModel.onCambiarAgrupacion(Agrupacion.ESTADO)
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals(Agrupacion.ESTADO, estado.agrupacion)
        assertEquals(
            listOf(
                RecuentoPorGrupo("Leídos", librosIniciales.count { it.leido }),
                RecuentoPorGrupo("Pendientes", librosIniciales.count { !it.leido }),
                RecuentoPorGrupo("Favoritos", librosIniciales.count { it.esFavorito })
            ),
            estado.datos
        )
    }

    @Test
    fun `al marcar un favorito su barra sube sola`() = runTest {
        val repositorio = crearRepositorio()
        val viewModel = EstadisticasViewModel(repositorio)
        escuchar(viewModel)
        viewModel.onCambiarAgrupacion(Agrupacion.ESTADO)
        advanceUntilIdle()
        val antes = viewModel.uiState.value.datos.first { it.etiqueta == "Favoritos" }.total

        repositorio.toggleFavorito(librosIniciales.first { !it.esFavorito }.id)
        advanceUntilIdle()

        val despues = viewModel.uiState.value.datos.first { it.etiqueta == "Favoritos" }.total
        assertEquals(antes + 1, despues)
    }

    @Test
    fun `con la biblioteca vacia el estado es vacio en las dos agrupaciones`() = runTest {
        val viewModel = EstadisticasViewModel(crearRepositorio(FakeLocalDataSource(emptyList())))
        escuchar(viewModel)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.vacio)

        // Por estado salen tres barras, pero todas valen 0: tampoco hay datos suficientes
        viewModel.onCambiarAgrupacion(Agrupacion.ESTADO)
        advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.datos.size)
        assertTrue(viewModel.uiState.value.vacio)
    }

    @Test
    fun `mientras carga no se considera vacio`() {
        assertFalse(EstadisticasUiState(cargando = true).vacio)
    }
}
