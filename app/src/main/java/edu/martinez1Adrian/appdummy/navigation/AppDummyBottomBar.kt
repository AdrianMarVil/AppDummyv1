package edu.martinez1Adrian.appdummy.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

// Una pestaña de la barra: T es el tipo de la ruta (Listado, Favoritos...)
data class ItemNavegacion<T : Any>(
    val titulo: String,
    val icono: ImageVector,
    val ruta: T
)

val itemsBottomBar = listOf(
    ItemNavegacion("Listado", Icons.AutoMirrored.Filled.List, Listado),
    ItemNavegacion("Favoritos", Icons.Default.Favorite, Favoritos)
)

// Indica si el destino actual es una de las pestañas: fuera de ellas la barra no se muestra
fun NavDestination?.esPestana(): Boolean =
    itemsBottomBar.any { item -> this?.hierarchy?.any { it.hasRoute(item.ruta::class) } == true }

@Composable
fun AppDummyBottomBar(
    destinoActual: NavDestination?,
    onItemSeleccionado: (ItemNavegacion<*>) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        itemsBottomBar.forEach { item ->
            val seleccionado = destinoActual?.hierarchy?.any { it.hasRoute(item.ruta::class) } == true
            NavigationBarItem(
                selected = seleccionado,
                onClick = { onItemSeleccionado(item) },
                icon = { Icon(imageVector = item.icono, contentDescription = item.titulo) },
                label = { Text(item.titulo) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppDummyBottomBarPreview() {
    AppDummyv1Theme {
        AppDummyBottomBar(destinoActual = null, onItemSeleccionado = {})
    }
}
