package edu.martinez1Adrian.appdummy

import android.app.Application
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository

class AppDummyApplication : Application() {

    // Una sola instancia compartida por todos los ViewModels (sin frameworks de inyección)
    val librosRepository: LibrosRepository by lazy { LibrosRepository() }
}
