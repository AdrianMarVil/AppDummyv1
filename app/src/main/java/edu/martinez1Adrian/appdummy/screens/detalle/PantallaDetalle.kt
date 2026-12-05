package edu.martinez1Adrian.appdummy.screens.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

@Composable
fun PantallaDetalle(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ContenidoDetalle(
        uiState = uiState,
        onVolver = onVolver,
        onToggleFavorito = viewModel::onToggleFavorito,
        onToggleLeido = viewModel::onToggleLeido,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoDetalle(
    uiState: DetalleUiState,
    onVolver: () -> Unit,
    onToggleFavorito: () -> Unit,
    onToggleLeido: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Detalle del libro") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        val contenidoModifier = Modifier.padding(paddingValues)
        when (uiState) {
            is DetalleUiState.Cargando -> Box(
                modifier = contenidoModifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            is DetalleUiState.NoEncontrado -> LibroNoEncontrado(
                onVolver = onVolver,
                modifier = contenidoModifier
            )
            is DetalleUiState.Exito -> FichaLibro(
                libro = uiState.libro,
                onToggleFavorito = onToggleFavorito,
                onToggleLeido = onToggleLeido,
                modifier = contenidoModifier
            )
        }
    }
}

@Composable
private fun FichaLibro(
    libro: Libro,
    onToggleFavorito: () -> Unit,
    onToggleLeido: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = libro.cover,
            contentDescription = "Portada de ${libro.titulo}",
            modifier = Modifier
                .width(200.dp)
                .height(290.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = libro.titulo,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = libro.autor,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        DatoLibro(etiqueta = "Año", valor = libro.year?.toString() ?: "Desconocido")
        DatoLibro(etiqueta = "ISBN", valor = libro.isbn)
        DatoLibro(etiqueta = "Estado", valor = if (libro.leido) "Leído" else "Pendiente de leer")

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilledTonalButton(onClick = onToggleFavorito, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (libro.esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (libro.esFavorito) "Favorito" else "Añadir")
            }
            OutlinedButton(onClick = onToggleLeido, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (libro.leido) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (libro.leido) "Leído" else "Marcar leído")
            }
        }
    }
}

@Composable
private fun DatoLibro(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LibroNoEncontrado(onVolver: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No se ha encontrado el libro",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onVolver) { Text("Volver") }
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaDetallePreview() {
    AppDummyv1Theme {
        ContenidoDetalle(
            uiState = DetalleUiState.Exito(librosIniciales.first()),
            onVolver = {},
            onToggleFavorito = {},
            onToggleLeido = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaDetalleNoEncontradoPreview() {
    AppDummyv1Theme {
        ContenidoDetalle(
            uiState = DetalleUiState.NoEncontrado,
            onVolver = {},
            onToggleFavorito = {},
            onToggleLeido = {}
        )
    }
}
