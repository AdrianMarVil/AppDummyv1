package edu.martinez1Adrian.appdummy.data.model

import edu.martinez1Adrian.appdummy.utils.OpenLibrary

/**
 * Los cinco libros de la v2. El FAB del listado los inserta en Room (ignorando los que ya existan)
 * y también los usan las @Preview. Llevan el prefijo /local/ porque no vienen de Open Library.
 */
val librosIniciales = listOf(
    Libro(
        id = "/local/1",
        titulo = "Cien años de soledad",
        autor = "Gabriel García Márquez",
        year = 1967,
        isbn = "9780307474728",
        cover = OpenLibrary.urlCaratulaPorIsbn("9780307474728"),
        esFavorito = true,
        leido = true
    ),
    Libro(
        id = "/local/2",
        titulo = "1984",
        autor = "George Orwell",
        year = 1949,
        isbn = "9780451524935",
        cover = OpenLibrary.urlCaratulaPorIsbn("9780451524935"),
        esFavorito = false,
        leido = true
    ),
    Libro(
        id = "/local/3",
        titulo = "El señor de los anillos",
        autor = "J.R.R. Tolkien",
        year = 1954,
        isbn = "9780544003415",
        cover = OpenLibrary.urlCaratulaPorIsbn("9780544003415"),
        esFavorito = true,
        leido = false
    ),
    Libro(
        id = "/local/4",
        titulo = "Fahrenheit 451",
        autor = "Ray Bradbury",
        year = 1953,
        isbn = "9781451673319",
        cover = OpenLibrary.urlCaratulaPorIsbn("9781451673319"),
        esFavorito = false,
        leido = false
    ),
    Libro(
        id = "/local/5",
        titulo = "Crónica de una muerte anunciada",
        autor = "Gabriel García Márquez",
        year = 1981,
        isbn = "9781400034710",
        cover = OpenLibrary.urlCaratulaPorIsbn("9781400034710"),
        esFavorito = false,
        leido = true
    )
)
