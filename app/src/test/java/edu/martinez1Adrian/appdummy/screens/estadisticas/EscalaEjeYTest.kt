package edu.martinez1Adrian.appdummy.screens.estadisticas

import org.junit.Assert.assertEquals
import org.junit.Test

// calcularEscala es una función pura: se prueba sin Canvas ni Android
class EscalaEjeYTest {

    @Test
    fun `con maximo 7 el paso es 2 y el eje llega a 8`() {
        assertEquals(EscalaEjeY(paso = 2, tope = 8), calcularEscala(7))
    }

    @Test
    fun `si el maximo es multiplo de 4 el tope coincide con el maximo`() {
        assertEquals(EscalaEjeY(paso = 2, tope = 8), calcularEscala(8))
    }

    @Test
    fun `con maximo 9 se redondea hacia arriba`() {
        assertEquals(EscalaEjeY(paso = 3, tope = 12), calcularEscala(9))
    }

    @Test
    fun `con valores pequenos el paso minimo es 1`() {
        assertEquals(EscalaEjeY(paso = 1, tope = 4), calcularEscala(1))
        assertEquals(EscalaEjeY(paso = 1, tope = 4), calcularEscala(3))
    }

    @Test
    fun `con maximo 0 no se divide entre 0`() {
        assertEquals(EscalaEjeY(paso = 1, tope = 4), calcularEscala(0))
    }
}
