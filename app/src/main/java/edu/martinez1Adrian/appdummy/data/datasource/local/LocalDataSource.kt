package edu.martinez1Adrian.appdummy.data.datasource.local

import edu.martinez1Adrian.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

/**
 * Única clase que conoce el DAO. El repositorio habla con ella y nunca con Room directamente.
 * Es `open` para que los tests puedan sustituirla por una versión en memoria (FakeLocalDataSource).
 */
open class LocalDataSource(private val dao: LibrosDao) {

    open fun observarTodos(): Flow<List<Libro>> = dao.observarTodos()

    open fun observarFavoritos(): Flow<List<Libro>> = dao.observarFavoritos()

    open fun observarPorTitulo(busqueda: String): Flow<List<Libro>> = dao.observarPorTitulo(busqueda)

    open fun observarPorId(id: String): Flow<Libro?> = dao.observarPorId(id)

    open suspend fun upsertConservandoFavorito(libros: List<Libro>) = dao.upsertConservandoFavorito(libros)

    open suspend fun toggleFavorito(id: String) = dao.toggleFavorito(id)

    open suspend fun toggleLeido(id: String) = dao.toggleLeido(id)

    open suspend fun insertarIgnorando(libros: List<Libro>) {
        dao.insertarIgnorando(libros)
    }

    open suspend fun obtenerAutores(): List<String>? = dao.obtenerAutores()

    open suspend fun obtenerPorId(id: String): Libro? = dao.obtenerPorId(id)

    open suspend fun guardar(libro: Libro) = dao.upsert(libro)
}
