package es.lasalle.endterm.data.series

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ShowConverters {
    @TypeConverter
    fun genresToJson(genres: List<String>): String =
        Gson().toJson(genres)

    @TypeConverter
    fun jsonToGenres(json: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson<List<String>>(json, type) ?: emptyList()
    }
}

@Database(
    entities = [ShowEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(ShowConverters::class)
abstract class ShowDatabase : RoomDatabase() {
    abstract fun showDao(): ShowDao

    companion object {
        @Volatile
        private var instance: ShowDatabase? = null

        fun getInstance(context: Context): ShowDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShowDatabase::class.java,
                    "showstream.db"
                ).build().also { instance = it }
            }
    }
}
