package edu.martinez1Adrian.appdummy.screens.detalle

import edu.martinez1Adrian.appdummy.data.model.Libro

sealed class DetalleUiState {
    data object Cargando : DetalleUiState()
    data class Exito(val libro: Libro) : DetalleUiState()
    // El id llegó por la ruta pero no existe ningún libro con él
    data object NoEncontrado : DetalleUiState()
}
