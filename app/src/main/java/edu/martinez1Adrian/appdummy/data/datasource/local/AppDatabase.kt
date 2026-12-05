package edu.martinez1Adrian.appdummy.data.datasource.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.librosIniciales

@Database(entities = [Libro::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun librosDao(): LibrosDao

    companion object {
        private const val NOMBRE_BD = "appdummy.db"

        // @Volatile: todos los hilos ven el valor más reciente de la instancia
        @Volatile
        private var instancia: AppDatabase? = null

        /** Devuelve siempre la misma base de datos (patrón singleton). */
        fun getDatabase(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE_BD
                )
                    .addCallback(PrecargaCallback)
                    .build()
                    .also { instancia = it }
            }
    }

    /**
     * Se ejecuta una sola vez, justo después de crear la base de datos por primera vez:
     * inserta los cinco libros de la v2 para que la app no arranque vacía.
     */
    private object PrecargaCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val converters = Converters()
            librosIniciales.forEach { libro ->
                val valores = ContentValues().apply {
                    put("id", libro.id)
                    put("titulo", libro.titulo)
                    put("autor", libro.autor)
                    put("anio_publicacion", libro.year)
                    put("isbn", libro.isbn)
                    put("url_portada", libro.cover)
                    put("es_favorito", libro.esFavorito)
                    put("leido", libro.leido)
                    put("temas", converters.desdeListaTexto(libro.temas))
                }
                db.insert("libros", SQLiteDatabase.CONFLICT_IGNORE, valores)
            }
        }
    }
}
