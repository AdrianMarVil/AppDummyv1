package edu.martinez1Adrian.appdummy.screens.listado

import edu.martinez1Adrian.appdummy.data.model.Libro

sealed class LibrosUiState {
    data object Cargando : LibrosUiState()

    data class Exito(
        val libros: List<Libro>,
        val autores: List<String> = emptyList(),
        val textoBusqueda: String = "",
        val autorSeleccionado: String? = null
    ) : LibrosUiState()

    data class Error(val mensaje: String) : LibrosUiState()
}
