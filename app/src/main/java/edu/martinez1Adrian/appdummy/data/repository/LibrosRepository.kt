package edu.martinez1Adrian.appdummy.data.repository

import edu.martinez1Adrian.appdummy.data.datasource.local.LocalDataSource
import edu.martinez1Adrian.appdummy.data.datasource.remote.RemoteDataSource
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

/**
 * Punto de entrada a los datos para los ViewModel. Room es la única fuente de verdad:
 * la UI lee siempre de los Flow locales y la red sólo se usa para buscar y actualizar.
 */
class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
) {

    // --- Room ---

    fun observarLibros(): Flow<List<Libro>> = localDataSource.observarTodos()

    fun observarFavoritos(): Flow<List<Libro>> = localDataSource.observarFavoritos()

    fun observarPorId(id: String): Flow<Libro?> = localDataSource.observarPorId(id)

    suspend fun toggleFavorito(id: String) = localDataSource.toggleFavorito(id)

    suspend fun toggleLeido(id: String) = localDataSource.toggleLeido(id)

    suspend fun insertarIgnorando(libros: List<Libro>) = localDataSource.insertarIgnorando(libros)

    suspend fun obtenerAutores(): List<String>? = localDataSource.obtenerAutores()

    suspend fun obtenerPorId(id: String): Libro? = localDataSource.obtenerPorId(id)

    suspend fun guardarLibro(libro: Libro) = localDataSource.guardar(libro)

    /** Lista estática de la v2 que el FAB del listado guarda en Room. */
    fun getLibros(): List<Libro> = librosIniciales

    // --- Open Library: devuelven Result, así ninguna excepción de red llega al ViewModel ---

    suspend fun buscarEnApiPorTitulo(titulo: String): Result<List<Libro>> =
        ejecutarPeticion { remoteDataSource.buscarPorTitulo(titulo) }

    suspend fun buscarEnApiPorIsbn(isbn: String): Result<Libro?> =
        ejecutarPeticion { remoteDataSource.buscarPorIsbn(isbn) }

    /** Centraliza el try/catch de todas las peticiones de red. */
    private suspend fun <T> ejecutarPeticion(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: IOException) {
            // No hay red, el servidor no responde o se ha agotado el timeout
            Result.failure(Exception("Sin conexión a internet. Comprueba la red."))
        } catch (e: HttpException) {
            // El servidor ha respondido, pero con un código de error
            Result.failure(Exception(mensajeDeError(e.code())))
        }

    private fun mensajeDeError(codigo: Int): String = when (codigo) {
        403 -> "Acceso denegado: se ha superado el límite de peticiones."
        404 -> "Recurso no encontrado en Open Library."
        429 -> "Demasiadas peticiones. Inténtalo dentro de unos segundos."
        in 500..599 -> "Error del servidor de Open Library ($codigo)."
        else -> "Error HTTP $codigo"
    }
}
