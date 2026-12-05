package edu.martinez1Adrian.appdummy.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsbnTest {

    @Test
    fun `normalizar quita guiones y espacios`() {
        assertEquals("9780451524935", Isbn.normalizar("978-0 451-52493-5"))
    }

    @Test
    fun `un ISBN-13 real es valido`() {
        assertTrue(Isbn.esValido13("9780451524935"))
    }

    @Test
    fun `si cambia el digito de control no es valido`() {
        assertFalse(Isbn.esValido13("9780451524936"))
    }

    @Test
    fun `con menos de 13 digitos o con letras no es valido`() {
        assertFalse(Isbn.esValido13("978045152493"))
        assertFalse(Isbn.esValido13("978045152493X"))
    }
}
