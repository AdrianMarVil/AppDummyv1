package edu.martinez1Adrian.appdummy.data.di

import android.content.Context
import edu.martinez1Adrian.appdummy.data.datasource.local.AppDatabase
import edu.martinez1Adrian.appdummy.data.datasource.local.LocalDataSource
import edu.martinez1Adrian.appdummy.data.datasource.remote.RemoteDataSource
import edu.martinez1Adrian.appdummy.data.datasource.remote.RetrofitClient
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import edu.martinez1Adrian.appdummy.utils.ObservadorConectividad
import okhttp3.OkHttpClient

/**
 * Contenedor de dependencias manual (sin Hilt ni Koin): dice QUÉ ofrece la capa de datos.
 * Los ViewModel sólo ven el repositorio; el OkHttpClient se expone para que Coil lo comparta.
 */
interface AppContainer {
    val librosRepository: LibrosRepository
    val okHttpClient: OkHttpClient
    val observadorConectividad: ObservadorConectividad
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

    override val okHttpClient: OkHttpClient by lazy { RetrofitClient.okHttpClient }

    private val remoteDataSource: RemoteDataSource by lazy {
        RemoteDataSource(RetrofitClient.openLibraryApiService)
    }

    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource, remoteDataSource)
    }

    // applicationContext: el observador vive tanto como la app; guardar el contexto
    // de una Activity provocaría una fuga de memoria
    override val observadorConectividad: ObservadorConectividad by lazy {
        ObservadorConectividad(context.applicationContext)
    }
}
