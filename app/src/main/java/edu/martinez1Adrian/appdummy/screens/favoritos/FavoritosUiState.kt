package edu.martinez1Adrian.appdummy.screens.favoritos

import edu.martinez1Adrian.appdummy.data.model.Libro

sealed class FavoritosUiState {
    data object Cargando : FavoritosUiState()
    // Estado vacío propio: no es un error, es que aún no hay favoritos
    data object Vacio : FavoritosUiState()
    data class ConFavoritos(val libros: List<Libro>) : FavoritosUiState()
}
