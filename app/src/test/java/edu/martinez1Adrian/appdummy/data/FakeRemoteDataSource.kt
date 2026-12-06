package edu.martinez1Adrian.appdummy.data

import edu.martinez1Adrian.appdummy.data.datasource.remote.OpenLibraryApiService
import edu.martinez1Adrian.appdummy.data.datasource.remote.RemoteDataSource
import edu.martinez1Adrian.appdummy.data.datasource.remote.dto.BusquedaResponseDto
import edu.martinez1Adrian.appdummy.data.model.Libro
import java.io.IOException

/**
 * RemoteDataSource sin red para los tests: devuelve una lista fija o, si debeFallar es true,
 * lanza IOException como si no hubiera conexión.
 */
class FakeRemoteDataSource(
    private val librosRemotos: List<Libro> = emptyList(),
    private val debeFallar: Boolean = false
) : RemoteDataSource(
    // La API no se usa: las dos funciones están sobrescritas abajo
    apiService = object : OpenLibraryApiService {
        override suspend fun buscarPorTitulo(titulo: String, campos: String, limite: Int, pagina: Int) =
            BusquedaResponseDto()
        override suspend fun buscar(consulta: String, campos: String, limite: Int, pagina: Int) =
            BusquedaResponseDto()
    }
) {
    // Cuántas búsquedas por título se han hecho: sirve para comprobar el debounce
    var busquedasPorTitulo = 0
        private set

    override suspend fun buscarPorTitulo(titulo: String, limite: Int): List<Libro> {
        busquedasPorTitulo++
        if (debeFallar) throw IOException("Sin conexión simulada")
        return librosRemotos.filter { it.titulo.contains(titulo, ignoreCase = true) }.take(limite)
    }

    // Cuántas búsquedas por ISBN se han hecho: sirve para comprobar la sincronización
    var busquedasPorIsbn = 0
        private set

    override suspend fun buscarPorIsbn(isbn: String): Libro? {
        busquedasPorIsbn++
        if (debeFallar) throw IOException("Sin conexión simulada")
        return librosRemotos.find { it.isbn == isbn }
    }
}
