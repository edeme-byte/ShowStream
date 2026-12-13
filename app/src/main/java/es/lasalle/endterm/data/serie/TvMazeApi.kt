package es.lasalle.endterm.data.series

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class TvMazeShowDto(
    val id: Int,
    val name: String,
    val premiered: String? = null,
    val status: String? = null,
    val rating: TvMazeRatingDto? = null,
    val genres: List<String>? = null,
    val language: String? = null,
    val network: TvMazeChannelDto? = null,
    val webChannel: TvMazeChannelDto? = null,
    val image: TvMazeImageDto? = null,
    val summary: String? = null,
    val officialSite: String? = null
)

data class TvMazeRatingDto(
    val average: Double? = null
)

data class TvMazeChannelDto(
    val name: String? = null
)

data class TvMazeImageDto(
    val medium: String? = null,
    val original: String? = null
)

fun TvMazeShowDto.toEntity(): ShowEntity =
    ShowEntity(
        id = id,
        name = name,
        premiered = premiered,
        status = status,
        ratingAverage = rating?.average,
        genres = genres.orEmpty(),
        language = language,
        networkName = network?.name ?: webChannel?.name,
        imageMedium = image?.medium,
        imageOriginal = image?.original,
        summary = summary,
        officialSite = officialSite
    )

interface TvMazeApi {
    @GET("shows")
    suspend fun getShows(): List<TvMazeShowDto>
}

object TvMazeApiProvider {
    val service: TvMazeApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.tvmaze.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TvMazeApi::class.java)
    }
}