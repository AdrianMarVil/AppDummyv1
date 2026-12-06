package edu.martinez1Adrian.appdummy.data.repository

/**
 * Resumen de una sincronización. NO contiene libros: los datos llegan a la UI
 * por el Flow de Room, no por este objeto.
 */
data class ResultadoSincronizacion(
    val actualizados: Int = 0,   // libros cuyos datos ha devuelto la API
    val sinCambios: Int = 0,     // libros comprobados sin resultado en la API
    val error: String? = null    // mensaje si la sincronización se interrumpió
) {
    val comprobados: Int get() = actualizados + sinCambios
    val haFallado: Boolean get() = error != null
}
