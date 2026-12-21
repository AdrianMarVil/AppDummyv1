package edu.martinez1Adrian.appdummy.data.datasource.local

import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.RecuentoPorGrupo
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

    open suspend fun upsertConservandoFavorito(libros: List<Libro>, instante: Long) =
        dao.upsertConservandoFavorito(libros, instante)

    open suspend fun toggleFavorito(id: String) = dao.toggleFavorito(id)

    open suspend fun toggleLeido(id: String) = dao.toggleLeido(id)

    open suspend fun insertarIgnorando(libros: List<Libro>) {
        dao.insertarIgnorando(libros)
    }

    open suspend fun obtenerAutores(): List<String>? = dao.obtenerAutores()

    open suspend fun obtenerPorId(id: String): Libro? = dao.obtenerPorId(id)

    open suspend fun guardar(libro: Libro) = dao.upsert(libro)

    // --- Estadísticas (reto E) ---

    open fun recuentoPorDecada(): Flow<List<RecuentoPorGrupo>> = dao.recuentoPorDecada()

    open fun recuentoPorEstado(): Flow<List<RecuentoPorGrupo>> = dao.recuentoPorEstado()

    // --- Sincronización (T6) ---

    open suspend fun obtenerCaducados(anteriorA: Long, maximo: Int): List<Libro> =
        dao.obtenerCaducados(anteriorA, maximo)

    open fun observarUltimaSincronizacion(): Flow<Long?> = dao.observarUltimaSincronizacion()

    open suspend fun marcarComprobado(id: String, instante: Long) =
        dao.marcarComprobado(id, instante)

    // Recibe el id LOCAL y los datos REMOTOS por separado: son dos cosas distintas
    open suspend fun refrescarDesdeRed(id: String, datos: Libro, instante: Long) =
        dao.actualizarDesdeRed(
            id = id,
            titulo = datos.titulo,
            autor = datos.autor,
            year = datos.year,
            isbn = datos.isbn,
            cover = datos.cover,
            actualizadoEn = instante
        )
}
