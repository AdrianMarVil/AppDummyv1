package edu.martinez1Adrian.appdummy.data.repository

import edu.martinez1Adrian.appdummy.data.model.Libro
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LibrosRepository {

    // Única fuente de verdad: listado, detalle y favoritos observan este flujo
    private val _libros = MutableStateFlow(librosEstaticos)
    val libros: StateFlow<List<Libro>> = _libros.asStateFlow()

    // Simula una carga lenta (red o base de datos) para que se vea el estado Cargando
    suspend fun obtenerLibros(): List<Libro> {
        delay(RETARDO_CARGA_MS)
        return _libros.value
    }

    fun obtenerLibroPorId(id: Int): Libro? = _libros.value.find { it.id == id }

    fun alternarFavorito(id: Int) {
        _libros.update { libros ->
            libros.map { if (it.id == id) it.copy(esFavorito = !it.esFavorito) else it }
        }
    }

    fun alternarLeido(id: Int) {
        _libros.update { libros ->
            libros.map { if (it.id == id) it.copy(leido = !it.leido) else it }
        }
    }

    companion object {
        const val RETARDO_CARGA_MS = 1_000L
    }
}

internal val librosEstaticos = listOf(
    Libro(
        id = 1,
        titulo = "Cien años de soledad",
        autor = "Gabriel García Márquez",
        year = 1967,
        isbn = "978-0307474728",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1327881361i/320.jpg",
        esFavorito = true,
        leido = true
    ),
    Libro(
        id = 2,
        titulo = "1984",
        autor = "George Orwell",
        year = 1949,
        isbn = "978-0451524935",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1657781256i/5470.jpg",
        esFavorito = false,
        leido = true
    ),
    Libro(
        id = 3,
        titulo = "El señor de los anillos",
        autor = "J.R.R. Tolkien",
        year = 1954,
        isbn = "978-0544003415",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1566425108i/33.jpg",
        esFavorito = true,
        leido = false
    ),
    Libro(
        id = 4,
        titulo = "Fahrenheit 451",
        autor = "Ray Bradbury",
        year = 1953,
        isbn = "978-1451673319",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1383718290i/13079982.jpg",
        esFavorito = false,
        leido = false
    ),
    Libro(
        id = 5,
        titulo = "Crónica de una muerte anunciada",
        autor = "Gabriel García Márquez",
        year = 1981,
        isbn = "978-1400034710",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1585860361i/23878.jpg",
        esFavorito = false,
        leido = true
    )
)
