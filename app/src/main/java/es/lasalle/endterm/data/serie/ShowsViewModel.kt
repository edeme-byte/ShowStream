package es.lasalle.endterm.data.series

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException

class ShowsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ShowDatabase.getInstance(application)
    private val repository = ShowRepository(dao = database.showDao())

    val shows: StateFlow<List<ShowEntity>> =
        repository.shows.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        refreshShows()
    }

    fun refreshShows() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                repository.refreshShows()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage =
                    "No se pudieron cargar las series. Comprueba tu conexión."
            } finally {
                isLoading = false
            }
        }
    }
}