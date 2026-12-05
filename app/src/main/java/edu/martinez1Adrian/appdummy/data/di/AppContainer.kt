package edu.martinez1Adrian.appdummy.data.di

import android.content.Context
import edu.martinez1Adrian.appdummy.data.datasource.local.AppDatabase
import edu.martinez1Adrian.appdummy.data.datasource.local.LocalDataSource
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository

/**
 * Contenedor de dependencias manual (sin Hilt ni Koin): dice QUÉ ofrece la capa de datos.
 * Los ViewModel sólo ven el repositorio; la base de datos y las fuentes de datos quedan escondidas.
 */
interface AppContainer {
    val librosRepository: LibrosRepository
}

/**
 * Implementación real: dice CÓMO se construye cada pieza. `by lazy` crea cada objeto
 * la primera vez que se usa y después devuelve siempre la misma instancia.
 */
class DefaultAppContainer(private val context: Context) : AppContainer {

    private val database by lazy { AppDatabase.getDatabase(context) }

    private val localDataSource: LocalDataSource by lazy {
        LocalDataSource(database.libroDao())
    }

    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource)
    }
}
