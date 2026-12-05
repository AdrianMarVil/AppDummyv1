package edu.martinez1Adrian.appdummy.data.datasource.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

/**
 * SQLite sólo guarda números, texto y bytes. Estos conversores le dicen a Room cómo guardar
 * tipos que no entiende: una lista de textos como JSON y una fecha como milisegundos (Long).
 * Se registran en AppDatabase con @TypeConverters.
 */
class Converters {

    @TypeConverter
    fun stringListToJson(value: List<String>): String = Gson().toJson(value)

    @TypeConverter
    fun jsonToStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, type)
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun timestampToDate(value: Long?): Date? = value?.let { Date(it) }
}
