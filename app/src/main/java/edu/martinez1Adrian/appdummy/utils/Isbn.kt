package edu.martinez1Adrian.appdummy.utils

object Isbn {

    /** Quita guiones, espacios y cualquier cosa que no sea un dígito: "978-84-376" → "97884376". */
    fun normalizar(texto: String): String = texto.filter { it.isDigit() }

    /**
     * Comprueba el dígito de control de un ISBN-13: se multiplican los dígitos
     * alternativamente por 1 y por 3, y la suma tiene que ser múltiplo de 10.
     */
    fun esValido13(texto: String): Boolean {
        if (texto.length != 13 || !texto.all { it.isDigit() }) return false
        val suma = texto.mapIndexed { indice, caracter ->
            (caracter - '0') * if (indice % 2 == 0) 1 else 3
        }.sum()
        return suma % 10 == 0
    }
}
