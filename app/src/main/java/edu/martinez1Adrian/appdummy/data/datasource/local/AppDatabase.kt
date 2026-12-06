package edu.martinez1Adrian.appdummy.data.datasource.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import edu.martinez1Adrian.appdummy.data.model.Libro

// version = 2: en la v1 no existía la columna actualizado_en ni los índices
@Database(entities = [Libro::class], version = 2, exportSchema = true)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun libroDao(): LibrosDao

    companion object {
        // @Volatile: todos los hilos ven siempre el valor más reciente de INSTANCE
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Devuelve siempre la misma base de datos (instancia única). */
        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "appdummy_database"
                )
                    // Si cambia la versión, borra las tablas y las crea de nuevo
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
