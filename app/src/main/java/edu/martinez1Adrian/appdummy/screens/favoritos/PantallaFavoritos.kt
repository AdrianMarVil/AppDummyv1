package edu.martinez1Adrian.appdummy.screens.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.screens.listado.ItemLibro
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

@Composable
fun PantallaFavoritos(
    onNavegaADetalle: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritosViewModel = viewModel(factory = FavoritosViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ContenidoFavoritos(
        uiState = uiState,
        onToggleFavorito = viewModel::onToggleFavorito,
        onToggleLeido = viewModel::onToggleLeido,
        onNavegaADetalle = onNavegaADetalle,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoFavoritos(
    uiState: FavoritosUiState,
    onToggleFavorito: (String) -> Unit,
    onToggleLeido: (String) -> Unit,
    onNavegaADetalle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Favoritos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        val contenidoModifier = Modifier.padding(paddingValues)
        when (uiState) {
            is FavoritosUiState.Cargando -> Box(
                modifier = contenidoModifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            is FavoritosUiState.Vacio -> FavoritosVacio(modifier = contenidoModifier)
            is FavoritosUiState.ConFavoritos -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = contenidoModifier.fillMaxSize()
            ) {
                items(uiState.libros, key = { it.id }) { libro ->
                    // Se reutiliza la misma tarjeta que en el listado
                    ItemLibro(
                        libro = libro,
                        onToggleFavorito = { onToggleFavorito(libro.id) },
                        onToggleLeido = { onToggleLeido(libro.id) },
                        onClick = { onNavegaADetalle(libro.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritosVacio(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.FavoriteBorder,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Todavía no tienes favoritos",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Pulsa el corazón de un libro en el listado para guardarlo aquí",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaFavoritosPreview() {
    AppDummyv1Theme {
        ContenidoFavoritos(
            uiState = FavoritosUiState.ConFavoritos(librosIniciales.filter { it.esFavorito }),
            onToggleFavorito = {},
            onToggleLeido = {},
            onNavegaADetalle = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaFavoritosVacioPreview() {
    AppDummyv1Theme {
        ContenidoFavoritos(
            uiState = FavoritosUiState.Vacio,
            onToggleFavorito = {},
            onToggleLeido = {},
            onNavegaADetalle = {}
        )
    }
}
