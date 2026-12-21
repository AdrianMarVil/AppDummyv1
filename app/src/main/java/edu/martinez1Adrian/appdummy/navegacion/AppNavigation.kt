package edu.martinez1Adrian.appdummy.navegacion

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.martinez1Adrian.appdummy.screens.bienvenida.PantallaBienvenida
import edu.martinez1Adrian.appdummy.screens.detalle.PantallaDetalle
import edu.martinez1Adrian.appdummy.screens.estadisticas.PantallaEstadisticas
import edu.martinez1Adrian.appdummy.screens.favoritos.PantallaFavoritos
import edu.martinez1Adrian.appdummy.screens.listado.PantallaListado
import edu.martinez1Adrian.appdummy.screens.nuevo.PantallaNuevoLibro
import edu.martinez1Adrian.appdummy.screens.permisos.PantallaGestionPermisos
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

// Único sitio que conoce el NavController: las pantallas sólo reciben lambdas
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    // Se recompone cada vez que cambia la pantalla de arriba de la pila
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination

    // El tema se aplica aquí para que MainActivity sólo tenga que llamar a AppNavigation()
    AppDummyv1Theme {
        Scaffold(
            modifier = modifier,
            // Las pantallas ya gestionan barra de estado y de navegación con su propio Scaffold
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (destinoActual.esPestana()) {
                    AppDummyBottomBar(
                        destinoActual = destinoActual,
                        onItemSeleccionado = { item ->
                            navController.navigate(item.ruta) {
                                // Listado es la raíz de las pestañas (Inicio ya no está en la pila).
                                // saveState guarda el estado de la pestaña que se abandona
                                popUpTo(Listado) { saveState = true }
                                // No apila otra copia si ya estás en esa pestaña
                                launchSingleTop = true
                                // Recupera el estado guardado al volver a la pestaña
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Inicio,
                modifier = Modifier
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
            ) {
                composable<Inicio> {
                    PantallaBienvenida(
                        onEntrar = {
                            navController.navigate(Listado) {
                                // Se saca Bienvenida de la pila: "atrás" desde el listado cierra la app
                                popUpTo(Inicio) { inclusive = true }
                            }
                        }
                    )
                }

                composable<Listado> {
                    PantallaListado(
                        onAbrirPermisos = { navController.navigate(Permisos) },
                        // El id viaja dentro de la ruta: Detalle(id) no compila sin él
                        onNavegaADetalle = { id -> navController.navigate(Detalle(id)) },
                        onNavegaANuevoLibro = { navController.navigate(NuevoLibro) }
                    )
                }

                composable<NuevoLibro> {
                    // Al guardar o cancelar se vuelve al listado; Room ya avisa a la lista del libro nuevo
                    PantallaNuevoLibro(
                        onGuardado = { navController.navigateUp() },
                        onCancelar = { navController.navigateUp() }
                    )
                }

                composable<Detalle> {
                    PantallaDetalle(
                        onVolver = { navController.navigateUp() }
                    )
                }

                composable<Favoritos> {
                    PantallaFavoritos(
                        onNavegaADetalle = { id -> navController.navigate(Detalle(id)) }
                    )
                }

                composable<Estadisticas> {
                    PantallaEstadisticas()
                }

                composable<Permisos> {
                    PantallaGestionPermisos(
                        onVolver = { navController.navigateUp() }
                    )
                }
            }
        }
    }
}
