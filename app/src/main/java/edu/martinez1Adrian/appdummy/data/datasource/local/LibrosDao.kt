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
abstract class LibrosDao {

    // --- Lecturas reactivas: devuelven Flow y NO son suspend. Room vuelve a emitir
    // --- cada vez que cambia la tabla, así que la UI se actualiza sola.

    @Query("SELECT * FROM libros ORDER BY titulo COLLATE NOCASE")
    abstract fun observarTodos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE es_favorito = 1 ORDER BY titulo COLLATE NOCASE")
    abstract fun observarFavoritos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE id = :id")
    abstract fun observarPorId(id: String): Flow<Libro?>

    // --- Escrituras y lecturas puntuales: suspend, se ejecutan fuera del hilo principal.

    @Query("SELECT * FROM libros WHERE id = :id")
    abstract suspend fun obtenerPorId(id: String): Libro?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertarSiNoExisten(libros: List<Libro>)

    @Upsert
    abstract suspend fun upsert(libro: Libro)

    @Query("UPDATE libros SET es_favorito = NOT es_favorito WHERE id = :id")
    abstract suspend fun toggleFavorito(id: String)

    @Query("UPDATE libros SET leido = NOT leido WHERE id = :id")
    abstract suspend fun toggleLeido(id: String)

    /**
     * Inserta o actualiza los metadatos de un libro sin perder lo que ha marcado el usuario.
     * @Transaction hace que la lectura y la escritura sean una sola operación.
     */
    @Transaction
    open suspend fun upsertConservandoFavorito(libro: Libro) {
        val existente = obtenerPorId(libro.id)
        val aGuardar = if (existente == null) {
            libro
        } else {
            libro.copy(esFavorito = existente.esFavorito, leido = existente.leido)
        }
        upsert(aGuardar)
    }
}
