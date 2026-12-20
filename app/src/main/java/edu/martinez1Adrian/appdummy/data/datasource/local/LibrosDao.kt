package edu.martinez1Adrian.appdummy.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.RecuentoPorGrupo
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

    // --- Estadísticas (reto E): cuenta SQLite, no se cargan los libros para contarlos en Kotlin.

    // La división entera agrupa por década (1954 / 10 * 10 = 1950). Los libros sin año no cuentan.
    @Query(
        """SELECT (year / 10 * 10) || 's' AS etiqueta, COUNT(*) AS total
           FROM libros
           WHERE year IS NOT NULL AND year > 0
           GROUP BY year / 10
           ORDER BY year / 10"""
    )
    fun recuentoPorDecada(): Flow<List<RecuentoPorGrupo>>

    // Un libro leído y favorito cuenta en las dos barras: por eso son tres COUNT y no un GROUP BY
    @Query(
        """SELECT 'Leídos' AS etiqueta, COUNT(*) AS total FROM libros WHERE leido = 1
           UNION ALL
           SELECT 'Pendientes', COUNT(*) FROM libros WHERE leido = 0
           UNION ALL
           SELECT 'Favoritos', COUNT(*) FROM libros WHERE es_favorito = 1"""
    )
    fun recuentoPorEstado(): Flow<List<RecuentoPorGrupo>>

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

    // Actualiza sólo los campos que vienen de la red y la marca de tiempo:
    // no toca es_favorito ni leido, que son del usuario
    @Query(
        """UPDATE libros SET titulo = :titulo, autor = :autor, year = :year,
           isbn = :isbn, cover = :cover, actualizado_en = :actualizadoEn WHERE id = :id"""
    )
    suspend fun actualizarDesdeRed(
        id: String,
        titulo: String,
        autor: String,
        year: Int?,
        isbn: String,
        cover: String?,
        actualizadoEn: Long
    )

    // --- Sincronización (T6) ---

    // Libros que hay que refrescar: con ISBN (sin él no se encuentran en Open Library)
    // y comprobados antes de :anteriorA. Primero los más antiguos y como mucho :maximo.
    @Query(
        """SELECT * FROM libros
           WHERE isbn <> '' AND actualizado_en < :anteriorA
           ORDER BY actualizado_en ASC
           LIMIT :maximo"""
    )
    suspend fun obtenerCaducados(anteriorA: Long, maximo: Int): List<Libro>

    // Instante de la sincronización más reciente; null si la tabla está vacía
    @Query("SELECT MAX(actualizado_en) FROM libros")
    fun observarUltimaSincronizacion(): Flow<Long?>

    // Anota la comprobación sin cambiar los datos (Open Library no conoce ese ISBN)
    @Query("UPDATE libros SET actualizado_en = :instante WHERE id = :id")
    suspend fun marcarComprobado(id: String, instante: Long)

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
    suspend fun upsertConservandoFavorito(libros: List<Libro>, instante: Long) {
        val resultados = insertarIgnorando(libros)
        libros.forEachIndexed { indice, libro ->
            if (resultados[indice] == -1L) {
                actualizarDesdeRed(
                    id = libro.id,
                    titulo = libro.titulo,
                    autor = libro.autor,
                    year = libro.year,
                    isbn = libro.isbn,
                    cover = libro.cover,
                    actualizadoEn = instante
                )
            }
        }
    }
}
