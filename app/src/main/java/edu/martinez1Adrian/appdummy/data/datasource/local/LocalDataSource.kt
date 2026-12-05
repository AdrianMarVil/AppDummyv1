package edu.martinez1Adrian.appdummy.data.datasource.local

import edu.martinez1Adrian.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

/**
 * Única clase que conoce el DAO. El repositorio habla con ella y nunca con Room directamente,
 * así que si mañana cambiara la base de datos sólo habría que tocar este paquete.
 */
class LocalDataSource(private val dao: LibrosDao) {

    fun observarTodos(): Flow<List<Libro>> = dao.observarTodos()

    fun observarFavoritos(): Flow<List<Libro>> = dao.observarFavoritos()

    fun observarPorId(id: String): Flow<Libro?> = dao.observarPorId(id)

    suspend fun obtenerPorId(id: String): Libro? = dao.obtenerPorId(id)

    suspend fun guardar(libro: Libro) = dao.upsertConservandoFavorito(libro)

    suspend fun toggleFavorito(id: String) = dao.toggleFavorito(id)

    suspend fun toggleLeido(id: String) = dao.toggleLeido(id)
}
