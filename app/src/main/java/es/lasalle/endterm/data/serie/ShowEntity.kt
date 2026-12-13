package es.lasalle.endterm.data.series

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shows")
data class ShowEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val premiered: String?,
    val status: String?,
    val ratingAverage: Double?,
    val genres: List<String>,
    val language: String?,
    val networkName: String?,
    val imageMedium: String?,
    val imageOriginal: String?,
    val summary: String?,
    val officialSite: String?
)