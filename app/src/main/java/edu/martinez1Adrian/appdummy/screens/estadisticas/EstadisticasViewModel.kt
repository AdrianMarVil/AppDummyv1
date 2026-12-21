package edu.martinez1Adrian.appdummy.screens.estadisticas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.martinez1Adrian.appdummy.AppDummyApplication
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// flatMapLatest es @ExperimentalCoroutinesApi: hay que declararlo
@OptIn(ExperimentalCoroutinesApi::class)
class EstadisticasViewModel(
    private val repository: LibrosRepository
) : ViewModel() {

    // Lo que ha elegido el usuario; sólo el ViewModel lo modifica.
    // Vive en el ViewModel, así que se conserva al girar la pantalla
    private val _agrupacion = MutableStateFlow(Agrupacion.DECADA)

    /**
     * flatMapLatest: al cambiar de agrupación cancela la consulta anterior y abre la otra.
     * El recuento lo hace SQLite; aquí sólo se envuelve en el estado de la pantalla.
     * Sigue siendo reactivo: si cambia la tabla, Room vuelve a emitir.
     */
    val uiState: StateFlow<EstadisticasUiState> = _agrupacion
        .flatMapLatest { tipo ->
            val consulta = when (tipo) {
                Agrupacion.DECADA -> repository.observarRecuentoPorDecada()
                Agrupacion.ESTADO -> repository.observarRecuentoPorEstado()
            }
            consulta.map { datos ->
                EstadisticasUiState(agrupacion = tipo, datos = datos, cargando = false)
            }
        }
        // T4: si la consulta fallase, la pantalla muestra el estado vacío en vez de cerrarse
        .catch { emit(EstadisticasUiState(agrupacion = _agrupacion.value, cargando = false)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadisticasUiState()
        )

    fun onCambiarAgrupacion(nueva: Agrupacion) {
        _agrupacion.value = nueva
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                // T3: se reutiliza el repositorio del AppContainer, no se crea nada nuevo
                EstadisticasViewModel(app.container.librosRepository)
            }
        }
    }
}
