package edu.martinez1Adrian.appdummy.data.model

/**
 * Resultado de una consulta de agregación: una barra del gráfico de estadísticas.
 * No es una @Entity (no crea tabla): Room la rellena porque los alias de la consulta
 * (etiqueta, total) se llaman igual que estas propiedades.
 */
data class RecuentoPorGrupo(
    val etiqueta: String,
    val total: Int
)
