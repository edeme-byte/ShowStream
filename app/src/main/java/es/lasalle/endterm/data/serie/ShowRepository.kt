package es.lasalle.endterm.data.series

import kotlinx.coroutines.flow.Flow

class ShowRepository(
    private val api: TvMazeApi = TvMazeApiProvider.service,
    private val dao: ShowDao
) {
    val shows: Flow<List<ShowEntity>> = dao.observeAll()

    suspend fun refreshShows() {
        val showsFromApi = api.getShows().map { it.toEntity() }
        dao.insertAll(showsFromApi)
    }
}