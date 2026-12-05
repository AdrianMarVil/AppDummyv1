package edu.martinez1Adrian.appdummy.data.datasource.remote.dto

import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.utils.OpenLibrary

/**
 * Convierte el DTO de la red en el modelo de la app. Devuelve null si falta la clave o el título,
 * porque sin ellos el libro no se puede guardar. esFavorito y leido no vienen de la API:
 * se quedan con su valor por defecto (false).
 */
fun LibroDto.toLibro(isbnBuscado: String? = null): Libro? {
    val clave = key ?: return null
    val tituloLimpio = title?.takeIf { it.isNotBlank() } ?: return null

    // Prioridad: el ISBN que se buscó, después el primer ISBN-13, después el primero que haya
    val isbnElegido = isbnBuscado
        ?: isbn?.firstOrNull { it.length == 13 }
        ?: isbn?.firstOrNull()
        ?: ""

    val autores = authorName.orEmpty().filter { it.isNotBlank() }

    return Libro(
        id = clave,
        titulo = tituloLimpio,
        autor = if (autores.isEmpty()) "Autor desconocido" else autores.joinToString(", "),
        year = firstPublishYear,
        isbn = isbnElegido,
        cover = OpenLibrary.urlCaratulaPorId(coverId) ?: OpenLibrary.urlCaratulaPorIsbn(isbnElegido)
    )
}

/** Descarta los resultados que no se pueden convertir. */
fun List<LibroDto>.toLibros(): List<Libro> = mapNotNull { it.toLibro() }
