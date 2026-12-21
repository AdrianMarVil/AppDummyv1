package edu.martinez1Adrian.appdummy.data.repository

import edu.martinez1Adrian.appdummy.data.datasource.local.LocalDataSource
import edu.martinez1Adrian.appdummy.data.datasource.remote.RemoteDataSource
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.RecuentoPorGrupo
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

/**
 * Punto de entrada a los datos para los ViewModel. Room es la única fuente de verdad:
 * la UI lee siempre de los Flow locales y la red sólo se usa para buscar y actualizar.
 */
class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
) {
    companion object {
        // Un libro se considera "caducado" pasada una semana desde su comprobación
        private val PERIODO_VALIDEZ = 7.days

        // Tope de peticiones por sincronización: con la pausa de 1,1 s, 20 libros
        // son unos 22 segundos. El resto se refresca en la siguiente pasada.
        private const val MAXIMO_POR_SINCRONIZACION = 20

        // Open Library admite 1 petición/segundo a las apps anónimas: se deja margen
        private val PAUSA_ENTRE_PETICIONES = 1_100.milliseconds
    }

    // --- Room ---

    fun observarLibros(): Flow<List<Libro>> = localDataSource.observarTodos()

    // La búsqueda por título se resuelve en SQL, no filtrando en memoria
    fun observarPorTitulo(texto: String): Flow<List<Libro>> = localDataSource.observarPorTitulo(texto)

    fun observarUltimaSincronizacion(): Flow<Long?> = localDataSource.observarUltimaSincronizacion()

    fun observarFavoritos(): Flow<List<Libro>> = localDataSource.observarFavoritos()

    fun observarPorId(id: String): Flow<Libro?> = localDataSource.observarPorId(id)

    // Estadísticas: el recuento lo hace SQLite; la UI recibe ya las barras
    fun observarRecuentoPorDecada(): Flow<List<RecuentoPorGrupo>> = localDataSource.recuentoPorDecada()

    fun observarRecuentoPorEstado(): Flow<List<RecuentoPorGrupo>> = localDataSource.recuentoPorEstado()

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

    // --- Sincronización offline-first (T6) ---

    /**
     * Refresca los metadatos de los libros guardados. No devuelve libros: escribe en Room
     * y es el Flow de Room quien avisa a la interfaz.
     * forzar = false → sólo los caducados (al abrir la app)
     * forzar = true  → todos los libros con ISBN (pull-to-refresh)
     */
    suspend fun sincronizarBiblioteca(forzar: Boolean = false): ResultadoSincronizacion {
        val ahora = System.currentTimeMillis()
        val limite = if (forzar) ahora else ahora - PERIODO_VALIDEZ.inWholeMilliseconds

        val pendientes = localDataSource.obtenerCaducados(limite, MAXIMO_POR_SINCRONIZACION)
        if (pendientes.isEmpty()) return ResultadoSincronizacion()

        var actualizados = 0
        var sinCambios = 0

        for ((indice, libro) in pendientes.withIndex()) {
            // Límite de peticiones: se espera ANTES de cada petición menos la primera.
            // delay es suspend: no bloquea el hilo
            if (indice > 0) delay(PAUSA_ENTRE_PETICIONES)

            // Al primer fallo de red se abandona; lo ya escrito en Room se conserva.
            // El return de getOrElse sale de sincronizarBiblioteca (retorno no local)
            val remoto = ejecutarPeticion { remoteDataSource.buscarPorIsbn(libro.isbn) }
                .getOrElse { error ->
                    return ResultadoSincronizacion(actualizados, sinCambios, error.message)
                }

            val instante = System.currentTimeMillis()

            if (remoto == null) {
                // La API no conoce ese ISBN: se anota la comprobación y se sigue
                localDataSource.marcarComprobado(libro.id, instante)
                sinCambios++
            } else {
                localDataSource.refrescarDesdeRed(
                    id = libro.id, // id LOCAL, no el de la API
                    // Si la API devolviese el ISBN vacío, se conserva el del usuario
                    datos = remoto.copy(isbn = remoto.isbn.ifBlank { libro.isbn }),
                    instante = instante
                )
                actualizados++
            }
        }

        return ResultadoSincronizacion(actualizados, sinCambios)
    }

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
