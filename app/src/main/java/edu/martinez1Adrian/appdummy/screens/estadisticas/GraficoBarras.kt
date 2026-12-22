package edu.martinez1Adrian.appdummy.screens.estadisticas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.martinez1Adrian.appdummy.data.model.RecuentoPorGrupo
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

/**
 * Gráfico de barras dibujado a mano con Canvas (E3).
 * Eje Y a la izquierda con sus marcas numéricas, eje X abajo y el nombre de cada grupo bajo su barra.
 * La escala del eje Y sale de calcularEscala(), así la barra más alta nunca se sale (E6).
 */
@Composable
fun GraficoBarras(
    datos: List<RecuentoPorGrupo>,
    modifier: Modifier = Modifier
) {
    // TextMeasurer mide y prepara el texto para poder dibujarlo dentro del Canvas
    val medidorTexto = rememberTextMeasurer()

    // Los colores del tema se leen aquí: dentro del Canvas no se puede usar MaterialTheme
    val colorBarra = MaterialTheme.colorScheme.primary
    val colorEje = MaterialTheme.colorScheme.onSurfaceVariant
    val colorRejilla = MaterialTheme.colorScheme.outlineVariant
    val estiloTexto = MaterialTheme.typography.labelMedium.copy(color = colorEje)

    val escala = calcularEscala(datos.maxOfOrNull { it.total } ?: 0)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
    ) {
        // T4: sin datos no se dibuja nada (la pantalla ya muestra el estado vacío)
        if (datos.isEmpty()) return@Canvas

        // Márgenes para los números del eje Y (izquierda) y las etiquetas del eje X (abajo)
        val margenIzquierdo = 40.dp.toPx()
        val margenInferior = 28.dp.toPx()
        val margenSuperior = 8.dp.toPx()

        val anchoGrafico = size.width - margenIzquierdo
        val altoGrafico = size.height - margenInferior - margenSuperior
        val origen = Offset(margenIzquierdo, margenSuperior + altoGrafico)

        // Marcas del eje Y: 0, paso, 2 * paso... hasta el tope, con una línea de rejilla en cada una
        for (i in 0..DIVISIONES_EJE_Y) {
            val valor = i * escala.paso
            val y = origen.y - altoGrafico * valor / escala.tope
            if (i > 0) {
                drawLine(
                    color = colorRejilla,
                    start = Offset(origen.x, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
            val texto = medidorTexto.measure(valor.toString(), estiloTexto)
            drawText(
                textLayoutResult = texto,
                topLeft = Offset(
                    x = origen.x - texto.size.width - 6.dp.toPx(),
                    y = y - texto.size.height / 2
                )
            )
        }

        // Cada grupo ocupa una "ranura" del mismo ancho; la barra usa el 60 % y el resto es hueco
        val anchoRanura = anchoGrafico / datos.size
        val anchoBarra = anchoRanura * 0.6f

        datos.forEachIndexed { indice, grupo ->
            val altoBarra = altoGrafico * grupo.total / escala.tope
            val centroX = origen.x + anchoRanura * indice + anchoRanura / 2

            drawRect(
                color = colorBarra,
                topLeft = Offset(centroX - anchoBarra / 2, origen.y - altoBarra),
                size = Size(anchoBarra, altoBarra)
            )

            // Nombre del grupo centrado bajo su barra
            val etiqueta = medidorTexto.measure(grupo.etiqueta, estiloTexto)
            drawText(
                textLayoutResult = etiqueta,
                topLeft = Offset(
                    x = centroX - etiqueta.size.width / 2,
                    y = origen.y + 6.dp.toPx()
                )
            )
        }

        // Ejes: se dibujan al final para que queden por encima de las barras
        drawLine(
            color = colorEje,
            start = origen,
            end = Offset(origen.x, margenSuperior),
            strokeWidth = 2.dp.toPx()
        )
        drawLine(
            color = colorEje,
            start = origen,
            end = Offset(size.width, origen.y),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GraficoBarrasPreview() {
    AppDummyv1Theme {
        GraficoBarras(
            datos = listOf(
                RecuentoPorGrupo("1940s", 1),
                RecuentoPorGrupo("1950s", 2),
                RecuentoPorGrupo("1960s", 1),
                RecuentoPorGrupo("1980s", 7)
            )
        )
    }
}
