package edu.martinez1Adrian.appdummy.data.datasource.remote.dto

import com.google.gson.annotations.SerializedName

/** Respuesta completa de search.json: número de resultados y la lista de libros (docs). */
data class BusquedaResponseDto(
    @SerializedName("numFound") val numFound: Int? = null,
    @SerializedName("start") val start: Int? = null,
    @SerializedName("docs") val docs: List<LibroDto>? = null
)
