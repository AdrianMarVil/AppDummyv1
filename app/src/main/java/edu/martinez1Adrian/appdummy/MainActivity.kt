package edu.martinez1Adrian.appdummy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.martinez1Adrian.appdummy.data.repository.LibrosRepository
import edu.martinez1Adrian.appdummy.screens.bienvenida.PantallaBienvenida
import edu.martinez1Adrian.appdummy.screens.listado.PantallaListado
import edu.martinez1Adrian.appdummy.screens.permisos.PantallaGestionPermisos
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppDummyv1Theme {
                var pantallaActual by remember { mutableStateOf("bienvenida") }
                val librosRepository = remember { LibrosRepository() }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (pantallaActual) {
                        "bienvenida" -> {
                            PantallaBienvenida(
                                onEntrar = {
                                    pantallaActual = "listado"
                                }
                            )
                        }
                        "listado" -> {
                            PantallaListado(librosIniciales = librosRepository.obtenerLibros())

                            FloatingActionButton(
                                onClick = { pantallaActual = "permisos" },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Ir a Permisos"
                                )
                            }
                        }
                        "permisos" -> {
                            PantallaGestionPermisos()

                            FloatingActionButton(
                                onClick = { pantallaActual = "listado" },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.List,
                                    contentDescription = "Volver al Listado"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}