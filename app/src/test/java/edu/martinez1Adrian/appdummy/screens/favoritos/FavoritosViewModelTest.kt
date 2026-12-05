package edu.martinez1Adrian.appdummy.screens.favoritos

import edu.martinez1Adrian.appdummy.MainDispatcherRule
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.data.FakeLocalDataSource
import edu.martinez1Adrian.appdummy.data.FakeRemoteDataSource
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `muestra solo los libros marcados como favoritos`() = runTest {
        val viewModel = FavoritosViewModel(LibrosRepository(FakeLocalDataSource(), FakeRemoteDataSource()))
        // WhileSubscribed sólo calcula el estado si alguien lo está escuchando
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val esperados = librosIniciales.filter { it.esFavorito }.sortedBy { it.titulo }
        assertEquals(FavoritosUiState.ConFavoritos(esperados), viewModel.uiState.value)
    }

    @Test
    fun `al quitar todos los favoritos el estado es Vacio`() = runTest {
        val viewModel = FavoritosViewModel(LibrosRepository(FakeLocalDataSource(), FakeRemoteDataSource()))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        librosIniciales.filter { it.esFavorito }.forEach { viewModel.onToggleFavorito(it.id) }
        advanceUntilIdle()

        assertEquals(FavoritosUiState.Vacio, viewModel.uiState.value)
    }
}
