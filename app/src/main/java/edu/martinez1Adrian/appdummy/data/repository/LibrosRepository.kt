package edu.martinez1Adrian.appdummy.data.repository

import edu.martinez1Adrian.appdummy.data.datasource.local.LocalDataSource
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import kotlinx.coroutines.flow.Flow

/**
 * Punto de entrada a los datos para los ViewModel. Room es la única fuente de verdad:
 * todo lo que ve la UI sale de estos Flow, que Room vuelve a emitir cuando cambia la tabla.
 */
class LibrosRepository(
    private val localDataSource: LocalDataSource
) {

    fun observarLibros(): Flow<List<Libro>> = localDataSource.observarTodos()

    fun observarFavoritos(): Flow<List<Libro>> = localDataSource.observarFavoritos()

    fun observarPorId(id: String): Flow<Libro?> = localDataSource.observarPorId(id)

    suspend fun toggleFavorito(id: String) = localDataSource.toggleFavorito(id)

    suspend fun toggleLeido(id: String) = localDataSource.toggleLeido(id)

    suspend fun insertarIgnorando(libros: List<Libro>) = localDataSource.insertarIgnorando(libros)

    suspend fun obtenerAutores(): List<String>? = localDataSource.obtenerAutores()

    suspend fun obtenerPorId(id: String): Libro? = localDataSource.obtenerPorId(id)

    /** Lista estática de la v2 que el FAB del listado guarda en Room. */
    fun getLibros(): List<Libro> = librosIniciales
}
