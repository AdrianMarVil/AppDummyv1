package edu.martinez1Adrian.appdummy.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy

// Una pestaña de la barra: T es el tipo de la ruta (Listado, Favoritos...)
data class ItemNavegacion<T : Any>(
    val titulo: String,
    val icono: ImageVector,
    val ruta: T
)

val itemsBottomBar = listOf(
    ItemNavegacion("Listado", Icons.AutoMirrored.Filled.List, Listado),
    ItemNavegacion("Favoritos", Icons.Default.Favorite, Favoritos),
    ItemNavegacion("Estadísticas", Icons.Default.BarChart, Estadisticas)
)

// Indica si el destino actual corresponde a esta pestaña
fun NavDestination?.esDestinoDe(item: ItemNavegacion<*>): Boolean =
    this?.hierarchy?.any { it.hasRoute(item.ruta::class) } == true

// Indica si el destino actual es una de las pestañas: fuera de ellas la barra no se muestra
fun NavDestination?.esPestana(): Boolean = itemsBottomBar.any { esDestinoDe(it) }
