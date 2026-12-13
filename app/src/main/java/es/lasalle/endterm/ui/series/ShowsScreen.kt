package es.lasalle.endterm.ui.series

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import es.lasalle.endterm.data.series.ShowsViewModel
import androidx.compose.foundation.clickable
import es.lasalle.endterm.data.series.ShowEntity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

@Composable
fun ShowsScreen(
    modifier: Modifier = Modifier,
    showsViewModel: ShowsViewModel = viewModel(),
    onLogout: () -> Unit,
    onShowClick: (ShowEntity) -> Unit,
) {


    val shows by showsViewModel.shows.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Series",
                style = MaterialTheme.typography.headlineMedium
            )
            Button(onClick = { showsViewModel.refreshShows() }) {
                Text(
                    if (showsViewModel.errorMessage != null) {
                        "Reintentar"
                    } else {
                        "Actualizar"
                    }
                )
            }
            Button(onClick = onLogout) {
                Text("Cerrar sesión")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        showsViewModel.errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                }
            )
        }
        if (showsViewModel.isLoading && shows.isEmpty()) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .semantics {
                        contentDescription = "Cargando series"
                    }
            )
        } else if (shows.isEmpty()) {
            Text("No hay series para mostrar.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = shows,
                    key = { show -> show.id }
                ) { show ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onShowClick(show) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (show.imageMedium != null) {
                                AsyncImage(
                                    model = show.imageMedium,
                                    contentDescription = "Póster de ${show.name}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Imagen no disponible")
                                }
                            }

                            Text(
                                text = show.name,
                                style = MaterialTheme.typography.titleLarge
                            )

                            show.premiered?.let {
                                Text("Estreno: $it")
                            }

                            show.status?.let {
                                Text("Estado: $it")
                            }

                            if (show.genres.isNotEmpty()) {
                                Text("Géneros: ${show.genres.joinToString()}")
                            }

                            show.ratingAverage?.let {
                                Text("Valoración: $it")
                            }
                        }
                    }
                }
            }
        }
    }
}