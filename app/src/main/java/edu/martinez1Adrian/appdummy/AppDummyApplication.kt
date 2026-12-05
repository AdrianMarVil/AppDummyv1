package edu.martinez1Adrian.appdummy

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import edu.martinez1Adrian.appdummy.data.di.AppContainer
import edu.martinez1Adrian.appdummy.data.di.DefaultAppContainer

class AppDummyApplication : Application(), SingletonImageLoader.Factory {

    // Un solo contenedor para toda la app; las Factory de los ViewModel lo leen desde aquí
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }

    /**
     * Coil pide aquí su ImageLoader. Se le da el mismo OkHttpClient que usa Retrofit:
     * las portadas salen con el User-Agent de la app y se comparten conexiones y timeouts.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { container.okHttpClient }))
            }
            .crossfade(true)
            .build()
}
