package edu.martinez1Adrian.appdummy.data.model

/**
 * Los cinco libros de la v2. Se insertan en Room la primera vez que se crea la base de datos
 * y también los usan las @Preview y los tests.
 */
val librosIniciales = listOf(
    Libro(
        id = "9780307474728",
        titulo = "Cien años de soledad",
        autor = "Gabriel García Márquez",
        year = 1967,
        isbn = "978-0307474728",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1327881361i/320.jpg",
        esFavorito = true,
        leido = true,
        temas = listOf("Realismo mágico", "Familia")
    ),
    Libro(
        id = "9780451524935",
        titulo = "1984",
        autor = "George Orwell",
        year = 1949,
        isbn = "978-0451524935",
        cover = "https://covers.openlibrary.org/b/isbn/9780451524935-L.jpg",
        esFavorito = false,
        leido = true,
        temas = listOf("Distopía", "Política")
    ),
    Libro(
        id = "9780544003415",
        titulo = "El señor de los anillos",
        autor = "J.R.R. Tolkien",
        year = 1954,
        isbn = "978-0544003415",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1566425108i/33.jpg",
        esFavorito = true,
        leido = false,
        temas = listOf("Fantasía", "Aventura")
    ),
    Libro(
        id = "9781451673319",
        titulo = "Fahrenheit 451",
        autor = "Ray Bradbury",
        year = 1953,
        isbn = "978-1451673319",
        cover = "https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1383718290i/13079982.jpg",
        esFavorito = false,
        leido = false,
        temas = listOf("Distopía", "Censura")
    ),
    Libro(
        id = "9781400034710",
        titulo = "Crónica de una muerte anunciada",
        autor = "Gabriel García Márquez",
        year = 1981,
        isbn = "978-1400034710",
        cover = "https://covers.openlibrary.org/b/isbn/9781400034710-L.jpg",
        esFavorito = false,
        leido = true,
        temas = listOf("Novela corta")
    )
)
