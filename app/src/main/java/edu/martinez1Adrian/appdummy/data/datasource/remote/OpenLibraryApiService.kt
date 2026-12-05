package edu.martinez1Adrian.appdummy.data.datasource.remote

import edu.martinez1Adrian.appdummy.data.datasource.remote.dto.BusquedaResponseDto
import edu.martinez1Adrian.appdummy.utils.OpenLibrary
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Endpoints de Open Library. Retrofit genera la implementación: cada @Query
 * se añade a la URL (search.json?title=...&fields=...&limit=...&page=...).
 */
interface OpenLibraryApiService {

    @GET("search.json")
    suspend fun buscarPorTitulo(
        @Query("title") titulo: String,
        @Query("fields") campos: String = OpenLibrary.CAMPOS,
        @Query("limit") limite: Int = 10,
        @Query("page") pagina: Int = 1
    ): BusquedaResponseDto

    // Búsqueda general; para un ISBN se usa consulta = "isbn:9780451524935"
    @GET("search.json")
    suspend fun buscar(
        @Query("q") consulta: String,
        @Query("fields") campos: String = OpenLibrary.CAMPOS,
        @Query("limit") limite: Int = 10,
        @Query("page") pagina: Int = 1
    ): BusquedaResponseDto
}
