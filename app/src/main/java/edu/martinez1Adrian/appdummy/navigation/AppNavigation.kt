package edu.martinez1Adrian.appdummy.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import edu.martinez1Adrian.appdummy.screens.bienvenida.PantallaBienvenida
import edu.martinez1Adrian.appdummy.screens.listado.PantallaListado
import edu.martinez1Adrian.appdummy.screens.permisos.PantallaGestionPermisos

// Único sitio que conoce el NavController: las pantallas sólo reciben lambdas
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Inicio,
        modifier = modifier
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
                onAbrirPermisos = { navController.navigate(Permisos) }
            )
        }

        composable<Permisos> {
            PantallaGestionPermisos(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
