package edu.martinez1Adrian.appdummy.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Libro de la biblioteca y, a la vez, fila de la tabla `libros`.
 * El id es un String porque los libros de Open Library se identifican por su clave (/works/OL...).
 * El índice sobre titulo acelera la búsqueda en SQL del listado (observarPorTitulo).
 */
@Entity(
    tableName = "libros",
    indices = [
        Index(value = ["titulo"]),
        Index(value = ["autor", "isbn"], unique = false)
    ]
)
data class Libro(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "titulo")
    val titulo: String,
    @ColumnInfo(name = "autor")
    val autor: String,
    @ColumnInfo(name = "year")
    val year: Int? = 1900,
    @ColumnInfo(name = "isbn")
    val isbn: String,
    @ColumnInfo(name = "cover")
    val cover: String? = null,
    // Campos sólo locales: la API no los conoce
    @ColumnInfo(name = "es_favorito")
    val esFavorito: Boolean = false,
    @ColumnInfo(name = "leido")
    val leido: Boolean = false,
    // Instante (epoch en milisegundos) de la última comprobación contra Open Library.
    // 0L significa "nunca sincronizado": así quedan los libros recién guardados.
    @ColumnInfo(name = "actualizado_en")
    val actualizadoEn: Long = 0L
)
