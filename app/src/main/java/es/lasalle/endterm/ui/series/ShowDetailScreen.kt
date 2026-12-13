package es.lasalle.endterm.ui.series

import android.content.Intent
import android.net.Uri
import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import es.lasalle.endterm.data.series.ShowEntity

@Composable
fun ShowDetailScreen(
    show: ShowEntity,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanSummary = remember(show.summary) {
        Html.fromHtml(
            show.summary.orEmpty(),
            Html.FROM_HTML_MODE_COMPACT
        ).toString()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Volver")
        }

        val imageUrl = show.imageOriginal ?: show.imageMedium

        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Póster de ${show.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text("Imagen no disponible")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = show.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        show.genres.takeIf { it.isNotEmpty() }?.let {
            Text("Géneros: ${it.joinToString()}")
        }
        show.premiered?.let { Text("Estreno: $it") }
        show.status?.let { Text("Estado: $it") }
        show.ratingAverage?.let { Text("Valoración: $it") }
        show.language?.let { Text("Idioma: $it") }
        show.networkName?.let { Text("Cadena o plataforma: $it") }

        if (cleanSummary.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Resumen", style = MaterialTheme.typography.titleLarge)
            Text(cleanSummary)
        }

        val officialSite = show.officialSite?.takeIf { it.isNotBlank() }
        if (officialSite != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(officialSite))
                    )
                }
            ) {
                Text("Más info (sitio oficial)")
            }
        }
    }
}