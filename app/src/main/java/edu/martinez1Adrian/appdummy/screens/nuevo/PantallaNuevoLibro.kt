package edu.martinez1Adrian.appdummy.screens.nuevo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import edu.martinez1Adrian.appdummy.screens.componentes.CaratulaLibro
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme
import edu.martinez1Adrian.appdummy.utils.Isbn

@Composable
fun PantallaNuevoLibro(
    onGuardado: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NuevoLibroViewModel = viewModel(factory = NuevoLibroViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Cuando el libro se ha guardado, se vuelve al listado
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    // Los mensajes (errores de red, ISBN no válido...) se muestran una vez y se limpian
    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    ContenidoNuevoLibro(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onTituloCambiado = viewModel::onTituloCambiado,
        onAutorCambiado = viewModel::onAutorCambiado,
        onYearCambiado = viewModel::onYearCambiado,
        onIsbnCambiado = viewModel::onIsbnCambiado,
        onBuscarPorIsbn = viewModel::buscarPorIsbn,
        onSugerenciaSeleccionada = viewModel::onSugerenciaSeleccionada,
        onGuardar = viewModel::guardar,
        onCancelar = onCancelar,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoNuevoLibro(
    uiState: NuevoLibroUiState,
    onTituloCambiado: (String) -> Unit,
    onAutorCambiado: (String) -> Unit,
    onYearCambiado: (String) -> Unit,
    onIsbnCambiado: (String) -> Unit,
    onBuscarPorIsbn: () -> Unit,
    onSugerenciaSeleccionada: (Libro) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Añadir libro") },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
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
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.isbn,
                onValueChange = onIsbnCambiado,
                label = { Text("ISBN-13") },
                supportingText = { Text("Sólo dígitos; se comprueba el dígito de control") },
                // En rojo cuando ya hay 13 dígitos pero el dígito de control no cuadra
                isError = uiState.isbn.length == 13 && !Isbn.esValido13(uiState.isbn),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                trailingIcon = {
                    IconButton(onClick = onBuscarPorIsbn) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar por ISBN")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.titulo,
                onValueChange = onTituloCambiado,
                label = { Text("Título *") },
                supportingText = { Text("A partir de 3 caracteres se buscan sugerencias") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.buscando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (uiState.sugerencias.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    // Altura máxima: la lista hace scroll dentro del formulario
                    LazyColumn(modifier = Modifier.heightIn(max = 240.dp)) {
                        items(uiState.sugerencias, key = { it.id }) { libro ->
                            ListItem(
                                headlineContent = { Text(libro.titulo) },
                                supportingContent = {
                                    Text(libro.year?.let { "${libro.autor} ($it)" } ?: libro.autor)
                                },
                                leadingContent = {
                                    CaratulaLibro(
                                        coverUrl = libro.cover,
                                        titulo = libro.titulo,
                                        modifier = Modifier.width(40.dp)
                                    )
                                },
                                modifier = Modifier.clickable { onSugerenciaSeleccionada(libro) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }

            OutlinedTextField(
                value = uiState.autor,
                onValueChange = onAutorCambiado,
                label = { Text("Autor *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.year,
                    onValueChange = onYearCambiado,
                    label = { Text("Año") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                CaratulaLibro(
                    coverUrl = uiState.cover,
                    titulo = uiState.titulo,
                    modifier = Modifier.width(90.dp)
                )
            }

            Button(
                onClick = onGuardar,
                enabled = uiState.puedeGuardar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar en la biblioteca")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaNuevoLibroPreview() {
    AppDummyv1Theme {
        ContenidoNuevoLibro(
            uiState = NuevoLibroUiState(
                titulo = "fahren",
                sugerencias = librosIniciales.take(2)
            ),
            onTituloCambiado = {},
            onAutorCambiado = {},
            onYearCambiado = {},
            onIsbnCambiado = {},
            onBuscarPorIsbn = {},
            onSugerenciaSeleccionada = {},
            onGuardar = {},
            onCancelar = {}
        )
    }
}
