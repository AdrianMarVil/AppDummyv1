package edu.martinez1Adrian.appdummy.screens.listado

// Eventos de un solo disparo: se muestran una vez y no forman parte del estado
sealed class LibrosEvento {
    data class MostrarMensaje(val mensaje: String) : LibrosEvento()
}
