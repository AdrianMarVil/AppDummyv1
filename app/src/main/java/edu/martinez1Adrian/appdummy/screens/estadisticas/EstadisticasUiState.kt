package edu.martinez1Adrian.appdummy.screens.estadisticas

import edu.martinez1Adrian.appdummy.data.model.RecuentoPorGrupo

// Las dos formas de agrupar los libros (E2). titulo es el texto del FilterChip
enum class Agrupacion(val titulo: String) {
    DECADA("Por década"),
    ESTADO("Por estado")
}

data class EstadisticasUiState(
    val agrupacion: Agrupacion = Agrupacion.DECADA,
    val datos: List<RecuentoPorGrupo> = emptyList(),
    val cargando: Boolean = true
) {
    // Sin datos suficientes: no hay grupos o todos valen 0 (E6)
    val vacio: Boolean get() = !cargando && datos.sumOf { it.total } == 0
}
