package edu.martinez1Adrian.appdummy.screens.estadisticas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.martinez1Adrian.appdummy.data.model.RecuentoPorGrupo
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

@Composable
fun PantallaEstadisticas(
    modifier: Modifier = Modifier,
    viewModel: EstadisticasViewModel = viewModel(factory = EstadisticasViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ContenidoEstadisticas(
        uiState = uiState,
        onCambiarAgrupacion = viewModel::onCambiarAgrupacion,
        modifier = modifier
    )
}

// Sin estado: recibe el UiState y lambdas, así se puede previsualizar sin ViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoEstadisticas(
    uiState: EstadisticasUiState,
    onCambiarAgrupacion: (Agrupacion) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Estadísticas") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // E2 + E5: un chip por agrupación
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Agrupacion.entries.forEach { opcion ->
                    FilterChip(
                        selected = uiState.agrupacion == opcion,
                        onClick = { onCambiarAgrupacion(opcion) },
                        label = { Text(opcion.titulo) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            when {
                uiState.cargando -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                uiState.vacio -> EstadisticasVacio()
                // PROVISIONAL: en el commit 5 esta lista se sustituye por GraficoBarras (Canvas)
                else -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    uiState.datos.forEach { grupo ->
                        Text(
                            text = "${grupo.etiqueta}: ${grupo.total}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

// E6: mensaje cuando no hay datos suficientes para el gráfico
@Composable
private fun EstadisticasVacio(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.BarChart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No hay datos suficientes",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Añade libros con año de publicación o carga los ejemplos desde el listado",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaEstadisticasPreview() {
    AppDummyv1Theme {
        ContenidoEstadisticas(
            uiState = EstadisticasUiState(
                datos = listOf(
                    RecuentoPorGrupo("1950s", 2),
                    RecuentoPorGrupo("1990s", 5),
                    RecuentoPorGrupo("2010s", 3)
                ),
                cargando = false
            ),
            onCambiarAgrupacion = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaEstadisticasVacioPreview() {
    AppDummyv1Theme {
        ContenidoEstadisticas(
            uiState = EstadisticasUiState(cargando = false),
            onCambiarAgrupacion = {}
        )
    }
}
