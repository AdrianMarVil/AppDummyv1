package edu.martinez1Adrian.appdummy.utils

/** Constantes de Open Library y construcción de las URL de las portadas (Covers API). */
object OpenLibrary {
    const val BASE_URL = "https://openlibrary.org/"
    const val COVERS_URL = "https://covers.openlibrary.org/b/"

    // Sólo se piden los campos que se usan: la respuesta pesa mucho menos
    const val CAMPOS = "key,title,author_name,first_publish_year,isbn,cover_i"

    // Open Library pide un User-Agent que identifique la app (y permite más peticiones por segundo)
    const val USER_AGENT = "AppDummy/1.0 (proyecto PMDM)"

    // ?default=false: si no hay portada el servidor devuelve 404 y CaratulaLibro muestra la imagen de error
    fun urlCaratulaPorId(coverId: Int?, tamanyo: String = "L"): String? =
        coverId?.let { "${COVERS_URL}id/$it-$tamanyo.jpg?default=false" }

    fun urlCaratulaPorIsbn(isbn: String?, tamanyo: String = "L"): String? =
        isbn?.takeIf { it.isNotBlank() }?.let { "${COVERS_URL}isbn/$it-$tamanyo.jpg?default=false" }
}
