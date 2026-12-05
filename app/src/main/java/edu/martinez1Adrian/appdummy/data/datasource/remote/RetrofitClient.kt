package edu.martinez1Adrian.appdummy.data.datasource.remote

import edu.martinez1Adrian.appdummy.BuildConfig
import edu.martinez1Adrian.appdummy.utils.OpenLibrary
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Añade la cabecera User-Agent a TODAS las peticiones (también a las portadas de Coil)
    private val userAgentInterceptor = Interceptor { chain ->
        val peticion = chain.request().newBuilder()
            .header("User-Agent", OpenLibrary.USER_AGENT)
            .build()
        chain.proceed(peticion)
    }

    // Muestra en el Logcat (etiqueta okhttp.OkHttpClient) cada petición y su respuesta.
    // Sólo en debug: en release no se registra nada
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    // El orden importa: primero el User-Agent, después el logging, para que el log lo muestre
    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(userAgentInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(OpenLibrary.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val openLibraryApiService: OpenLibraryApiService =
        retrofit.create(OpenLibraryApiService::class.java)
}
