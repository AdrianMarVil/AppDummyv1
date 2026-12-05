package edu.martinez1Adrian.appdummy.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Libro de la biblioteca y, a la vez, fila de la tabla `libros`.
 * El id es el ISBN-13 sin guiones (o la clave de Open Library si el libro no tiene ISBN).
 */
@Entity(tableName = "libros")
data class Libro(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "titulo")
    val titulo: String,
    @ColumnInfo(name = "autor")
    val autor: String,
    @ColumnInfo(name = "anio_publicacion")
    val year: Int,
    @ColumnInfo(name = "isbn")
    val isbn: String,
    @ColumnInfo(name = "url_portada")
    val cover: String,
    @ColumnInfo(name = "es_favorito")
    val esFavorito: Boolean = false,
    @ColumnInfo(name = "leido")
    val leido: Boolean = false,
    // Se guarda como texto JSON gracias a Converters
    @ColumnInfo(name = "temas")
    val temas: List<String> = emptyList()
)
