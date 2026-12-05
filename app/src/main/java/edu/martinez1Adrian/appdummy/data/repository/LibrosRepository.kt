package edu.martinez1Adrian.appdummy.data.repository

import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LibrosRepository {

    // Única fuente de verdad: listado, detalle y favoritos observan este flujo
    private val _libros = MutableStateFlow(librosIniciales)
    val libros: StateFlow<List<Libro>> = _libros.asStateFlow()

    // Simula una carga lenta (red o base de datos) para que se vea el estado Cargando
    suspend fun obtenerLibros(): List<Libro> {
        delay(RETARDO_CARGA_MS)
        return _libros.value
    }

    fun obtenerLibroPorId(id: String): Libro? = _libros.value.find { it.id == id }

    fun alternarFavorito(id: String) {
        _libros.update { libros ->
            libros.map { if (it.id == id) it.copy(esFavorito = !it.esFavorito) else it }
        }
    }

    fun alternarLeido(id: String) {
        _libros.update { libros ->
            libros.map { if (it.id == id) it.copy(leido = !it.leido) else it }
        }
    }

    companion object {
        const val RETARDO_CARGA_MS = 1_000L
    }
}
