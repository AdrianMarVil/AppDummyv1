package edu.martinez1Adrian.appdummy.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import edu.martinez1Adrian.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

@Dao
interface LibrosDao {

    // --- Lecturas reactivas: devuelven Flow y NO llevan suspend. Room vuelve a emitir
    // --- cada vez que cambia la tabla, así que la UI se actualiza sola.

    @Query("SELECT * FROM libros ORDER BY year DESC")
    fun observarTodos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE es_favorito = 1 ORDER BY titulo ASC")
    fun observarFavoritos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE titulo LIKE '%' || :busqueda || '%' ORDER BY year DESC")
    fun observarPorTitulo(busqueda: String): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE id = :id")
    fun observarPorId(id: String): Flow<Libro?>

    // --- Lecturas puntuales y escrituras: suspend, se ejecutan fuera del hilo principal.

    @Query("SELECT * FROM libros WHERE id = :id")
    suspend fun obtenerPorId(id: String): Libro?

    @Query("SELECT DISTINCT autor FROM libros ORDER BY autor ASC")
    suspend fun obtenerAutores(): List<String>?

    // Devuelve -1 en las filas que ya existían (se ignoran, no se sobrescriben)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarIgnorando(libros: List<Libro>): List<Long>

    @Upsert
    suspend fun upsert(libro: Libro)

    // Actualiza sólo los campos que vienen de la red: no toca es_favorito ni leido
    @Query(
        """UPDATE libros SET titulo = :titulo, autor = :autor, year = :year,
           isbn = :isbn, cover = :cover WHERE id = :id"""
    )
    suspend fun actualizarDesdeRed(
        id: String,
        titulo: String,
        autor: String,
        year: Int?,
        isbn: String,
        cover: String?
    )

    @Query("UPDATE libros SET es_favorito = NOT es_favorito WHERE id = :id")
    suspend fun toggleFavorito(id: String)

    @Query("UPDATE libros SET leido = NOT leido WHERE id = :id")
    suspend fun toggleLeido(id: String)

    /**
     * Inserta los libros nuevos y, de los que ya existían, actualiza sólo los datos de la red.
     * Así el usuario no pierde sus marcas de favorito y leído.
     * @Transaction hace que todo se ejecute como una sola operación.
     */
    @Transaction
    suspend fun upsertConservandoFavorito(libros: List<Libro>) {
        val resultados = insertarIgnorando(libros)
        libros.forEachIndexed { indice, libro ->
            if (resultados[indice] == -1L) {
                actualizarDesdeRed(libro.id, libro.titulo, libro.autor, libro.year, libro.isbn, libro.cover)
            }
        }
    }
}
