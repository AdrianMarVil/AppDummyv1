package edu.martinez1Adrian.appdummy.data.datasource.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * SQLite no tiene columnas de tipo lista: la lista de temas se guarda como texto JSON
 * (por ejemplo `["Distopía","Política"]`) y se reconstruye al leer.
 */
class Converters {

    private val gson = Gson()
    private val tipoListaTexto = object : TypeToken<List<String>>() {}.type

    @TypeConverter
    fun desdeListaTexto(lista: List<String>): String = gson.toJson(lista)

    @TypeConverter
    fun aListaTexto(json: String): List<String> =
        gson.fromJson<List<String>>(json, tipoListaTexto) ?: emptyList()
}
