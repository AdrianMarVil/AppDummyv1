package edu.martinez1Adrian.appdummy.data.datasource.remote

import edu.martinez1Adrian.appdummy.data.datasource.remote.dto.toLibro
import edu.martinez1Adrian.appdummy.data.datasource.remote.dto.toLibros
import edu.martinez1Adrian.appdummy.data.model.Libro

/**
 * Única clase que habla con Retrofit. Convierte aquí los DTO en Libro:
 * ningún DTO sale de esta clase, el resto de la app sólo conoce el modelo.
 * Es `open` para que los tests puedan sustituirla (FakeRemoteDataSource).
 */
open class RemoteDataSource(private val apiService: OpenLibraryApiService) {

    open suspend fun buscarPorTitulo(titulo: String, limite: Int = 10): List<Libro> =
        apiService.buscarPorTitulo(titulo = titulo, limite = limite)
            .docs.orEmpty()
            .toLibros()

    open suspend fun buscarPorIsbn(isbn: String): Libro? =
        apiService.buscar(consulta = "isbn:$isbn", limite = 1)
            .docs?.firstOrNull()
            ?.toLibro(isbnBuscado = isbn)
}
