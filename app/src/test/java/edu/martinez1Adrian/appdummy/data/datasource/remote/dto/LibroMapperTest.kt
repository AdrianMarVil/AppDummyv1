package edu.martinez1Adrian.appdummy.data.datasource.remote.dto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class LibroMapperTest {

    private val dtoCompleto = LibroDto(
        key = "/works/OL1168007W",
        title = "1984",
        authorName = listOf("George Orwell"),
        firstPublishYear = 1949,
        isbn = listOf("0451524934", "9780451524935"),
        coverId = 153541
    )

    @Test
    fun `sin key el libro se descarta`() {
        assertNull(dtoCompleto.copy(key = null).toLibro())
    }

    @Test
    fun `sin titulo el libro se descarta`() {
        assertNull(dtoCompleto.copy(title = " ").toLibro())
    }

    @Test
    fun `se prefiere el ISBN de 13 digitos`() {
        assertEquals("9780451524935", dtoCompleto.toLibro()?.isbn)
    }

    @Test
    fun `el ISBN buscado tiene prioridad`() {
        assertEquals("9780451524936", dtoCompleto.toLibro(isbnBuscado = "9780451524936")?.isbn)
    }

    @Test
    fun `varios autores se unen con comas y sin autores sale Autor desconocido`() {
        val varios = dtoCompleto.copy(authorName = listOf("Ana", "Luis")).toLibro()
        val ninguno = dtoCompleto.copy(authorName = null).toLibro()

        assertEquals("Ana, Luis", varios?.autor)
        assertEquals("Autor desconocido", ninguno?.autor)
    }

    @Test
    fun `sin cover_i la portada se pide por ISBN`() {
        val libro = dtoCompleto.copy(coverId = null).toLibro()

        assertEquals("https://covers.openlibrary.org/b/isbn/9780451524935-L.jpg?default=false", libro?.cover)
    }

    @Test
    fun `los campos locales empiezan en false`() {
        val libro = dtoCompleto.toLibro()!!

        assertFalse(libro.esFavorito)
        assertFalse(libro.leido)
    }

    @Test
    fun `toLibros filtra los resultados no validos`() {
        val libros = listOf(dtoCompleto, dtoCompleto.copy(key = null)).toLibros()

        assertEquals(1, libros.size)
    }
}
