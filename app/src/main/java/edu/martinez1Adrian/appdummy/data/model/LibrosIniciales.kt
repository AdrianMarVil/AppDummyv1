package edu.martinez1Adrian.appdummy.data.model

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
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1327881361i/320.jpg",
        esFavorito = true,
        leido = true
    ),
    Libro(
        id = "/local/2",
        titulo = "1984",
        autor = "George Orwell",
        year = 1949,
        isbn = "9780451524935",
        cover = "https://covers.openlibrary.org/b/isbn/9780451524935-L.jpg",
        esFavorito = false,
        leido = true
    ),
    Libro(
        id = "/local/3",
        titulo = "El señor de los anillos",
        autor = "J.R.R. Tolkien",
        year = 1954,
        isbn = "9780544003415",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1566425108i/33.jpg",
        esFavorito = true,
        leido = false
    ),
    Libro(
        id = "/local/4",
        titulo = "Fahrenheit 451",
        autor = "Ray Bradbury",
        year = 1953,
        isbn = "9781451673319",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1383718290i/13079982.jpg",
        esFavorito = false,
        leido = false
    ),
    Libro(
        id = "/local/5",
        titulo = "Crónica de una muerte anunciada",
        autor = "Gabriel García Márquez",
        year = 1981,
        isbn = "9781400034710",
        cover = "https://covers.openlibrary.org/b/isbn/9781400034710-L.jpg",
        esFavorito = false,
        leido = true
    )
)
