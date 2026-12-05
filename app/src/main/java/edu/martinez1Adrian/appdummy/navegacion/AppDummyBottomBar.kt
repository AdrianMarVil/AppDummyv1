package edu.martinez1Adrian.appdummy.navegacion

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination
import edu.martinez1Adrian.appdummy.ui.theme.AppDummyv1Theme

@Composable
fun AppDummyBottomBar(
    destinoActual: NavDestination?,
    onItemSeleccionado: (ItemNavegacion<*>) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        itemsBottomBar.forEach { item ->
            NavigationBarItem(
                selected = destinoActual.esDestinoDe(item),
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
