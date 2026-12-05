package edu.martinez1Adrian.appdummy

import android.app.Application
import edu.martinez1Adrian.appdummy.data.di.AppContainer
import edu.martinez1Adrian.appdummy.data.di.DefaultAppContainer

class AppDummyApplication : Application() {

    // Un solo contenedor para toda la app; las Factory de los ViewModel lo leen desde aquí
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
