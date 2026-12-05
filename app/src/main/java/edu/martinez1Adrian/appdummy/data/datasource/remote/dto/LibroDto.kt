package edu.martinez1Adrian.appdummy.data.datasource.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Un resultado de search.json tal y como llega en el JSON.
 * Todo es nullable: Gson crea el objeto por reflexión sin pasar por el constructor de Kotlin,
 * así que un campo que falte en el JSON quedaría a null aunque el tipo dijera lo contrario.
 */
data class LibroDto(
    @SerializedName("key") val key: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("author_name") val authorName: List<String>? = null,
    @SerializedName("first_publish_year") val firstPublishYear: Int? = null,
    @SerializedName("isbn") val isbn: List<String>? = null,
    @SerializedName("cover_i") val coverId: Int? = null
)
