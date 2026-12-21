package edu.martinez1Adrian.appdummy.screens.estadisticas

import kotlin.math.ceil

const val DIVISIONES_EJE_Y = 4

/**
 * Escala del eje Y del gráfico: 4 divisiones de números enteros que llegan al máximo.
 * maximo = 7 -> paso 2, tope 8 (marcas 0, 2, 4, 6, 8).
 * maximo = 3 -> paso 1, tope 4. maximo = 0 -> paso 1, tope 4 (nunca se divide por 0).
 * Es una función pura: se puede probar con un test JVM sin abrir el Canvas.
 */
data class EscalaEjeY(val paso: Int, val tope: Int)

fun calcularEscala(maximo: Int): EscalaEjeY {
    val paso = maxOf(1, ceil(maximo / DIVISIONES_EJE_Y.toDouble()).toInt())
    return EscalaEjeY(paso = paso, tope = paso * DIVISIONES_EJE_Y)
}
