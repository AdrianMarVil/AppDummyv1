package edu.martinez1Adrian.appdummy.screens.listado

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

@Composable
fun PantallaListado(
    onAbrirPermisos: () -> Unit,
    onNavegaADetalle: (String) -> Unit,
    onNavegaANuevoLibro: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LibrosViewModel = viewModel(factory = LibrosViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Escucha los eventos sólo mientras la pantalla está visible
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.eventos.collect { evento ->
                when (evento) {
                    is LibrosEvento.MostrarMensaje -> {
                        // Si ya hay uno en pantalla, se sustituye en vez de hacer cola
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(evento.mensaje)
                    }
                }
            }
        }
    }

    ContenidoListado(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBusquedaCambiada = viewModel::onBusquedaCambiada,
        onAutorSeleccionado = viewModel::onAutorSeleccionado,
        onToggleFavorito = viewModel::onToggleFavorito,
        onToggleLeido = viewModel::onToggleLeido,
        onCargarEjemplos = viewModel::cargarLibrosDeEjemplo,
        onAbrirPermisos = onAbrirPermisos,
        onNavegaADetalle = onNavegaADetalle,
        onNavegaANuevoLibro = onNavegaANuevoLibro,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoListado(
    uiState: LibrosUiState,
    onBusquedaCambiada: (String) -> Unit,
    onAutorSeleccionado: (String?) -> Unit,
    onToggleFavorito: (String) -> Unit,
    onToggleLeido: (String) -> Unit,
    onCargarEjemplos: () -> Unit,
    onAbrirPermisos: () -> Unit,
    onNavegaADetalle: (String) -> Unit,
    onNavegaANuevoLibro: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavegaANuevoLibro) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Añadir libro"
                )
            }
        },
        topBar = {
            TopAppBar(
                title = { Text(text = "Catálogo de Libros") },
                actions = {
                    // Lo que antes hacía el FAB: guarda en Room los cinco libros de ejemplo
                    IconButton(onClick = onCargarEjemplos) {
                        Icon(
                            imageVector = Icons.Default.LibraryAdd,
                            contentDescription = "Cargar libros de ejemplo"
                        )
                    }
                    IconButton(onClick = onAbrirPermisos) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Permiso de cámara"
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
        when (uiState) {
            is LibrosUiState.Cargando -> EstadoCargando(Modifier.padding(paddingValues))
            is LibrosUiState.Error -> EstadoError(
                mensaje = uiState.mensaje,
                modifier = Modifier.padding(paddingValues)
            )
            is LibrosUiState.Exito -> ListadoExito(
                estado = uiState,
                onBusquedaCambiada = onBusquedaCambiada,
                onAutorSeleccionado = onAutorSeleccionado,
                onToggleFavorito = onToggleFavorito,
                onToggleLeido = onToggleLeido,
                onNavegaADetalle = onNavegaADetalle,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
private fun ListadoExito(
    estado: LibrosUiState.Exito,
    onBusquedaCambiada: (String) -> Unit,
    onAutorSeleccionado: (String?) -> Unit,
    onToggleFavorito: (String) -> Unit,
    onToggleLeido: (String) -> Unit,
    onNavegaADetalle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = estado.textoBusqueda,
            onValueChange = onBusquedaCambiada,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Buscar por título...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar"
                )
            },
            trailingIcon = {
                AnimatedVisibility(
                    visible = estado.textoBusqueda.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(onClick = { onBusquedaCambiada("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Limpiar búsqueda"
                        )
                    }
                }
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = estado.autorSeleccionado == null,
                onClick = { onAutorSeleccionado(null) },
                label = { Text("Todos") }
            )
            estado.autores.forEach { autor ->
                FilterChip(
                    selected = estado.autorSeleccionado == autor,
                    onClick = { onAutorSeleccionado(autor) },
                    label = { Text(autor) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (estado.libros.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = "Sin resultados",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No se encontraron libros",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(estado.libros, key = { it.id }) { libro ->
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
private fun EstadoCargando(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EstadoError(
    mensaje: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = mensaje, style = MaterialTheme.typography.titleMedium)
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaListadoPreview() {
    AppDummyv1Theme {
        ContenidoListado(
            uiState = LibrosUiState.Exito(
                libros = librosIniciales,
                autores = librosIniciales.map { it.autor }.distinct()
            ),
            onBusquedaCambiada = {},
            onAutorSeleccionado = {},
            onToggleFavorito = {},
            onToggleLeido = {},
            onCargarEjemplos = {},
            onAbrirPermisos = {},
            onNavegaADetalle = {},
            onNavegaANuevoLibro = {}
        )
    }
}
