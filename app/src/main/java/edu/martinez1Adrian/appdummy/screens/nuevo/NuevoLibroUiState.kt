package edu.martinez1Adrian.appdummy.screens.nuevo

import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.utils.Isbn

/**
 * Estado del formulario. Es una data class (no sealed) porque todos los campos conviven a la vez:
 * se cambia sólo lo necesario con copy().
 */
data class NuevoLibroUiState(
    val titulo: String = "",
    val autor: String = "",
    val year: String = "",
    val isbn: String = "",
    val cover: String? = null,
    // Clave de Open Library si el libro sale de una sugerencia; null si se escribe a mano
    val idOpenLibrary: String? = null,
    val sugerencias: List<Libro> = emptyList(),
    val buscando: Boolean = false,
    val mensaje: String? = null,
    val guardado: Boolean = false
) {
    // El ISBN es opcional, pero si se escribe tiene que ser un ISBN-13 válido
    val puedeGuardar: Boolean
        get() = titulo.isNotBlank() &&
            autor.isNotBlank() &&
            !buscando &&
            (isbn.isBlank() || Isbn.esValido13(isbn))
}
