package com.juanperez.holocron.ui.peliculas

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.juanperez.holocron.data.model.Pelicula
import com.juanperez.holocron.ui.components.ErrorView
import com.juanperez.holocron.ui.components.LoadingView

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Películas",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(onClick = onVolver) {
                    Text("Volver")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (val estado = uiState) {
                is PeliculasUiState.Loading -> LoadingView()

                is PeliculasUiState.Error -> ErrorView(
                    mensaje = estado.mensaje,
                    onReintentar = viewModel::reintentar
                )

                is PeliculasUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = estado.peliculas,
                            key = { it.id }
                        ) { pelicula ->
                            PeliculaItemCard(pelicula = pelicula)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeliculaItemCard(pelicula: Pelicula) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Director: ${pelicula.director}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Estreno: ${pelicula.fechaEstreno}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}