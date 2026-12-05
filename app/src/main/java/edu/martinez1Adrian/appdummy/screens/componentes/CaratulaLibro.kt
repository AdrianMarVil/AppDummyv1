package edu.martinez1Adrian.appdummy.screens.componentes

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import edu.martinez1Adrian.appdummy.R

/**
 * Portada reutilizable (listado, detalle y Añadir libro).
 * placeholder: se ve mientras descarga. error: se ve si falla o si el libro no tiene portada.
 */
@Composable
fun CaratulaLibro(
    coverUrl: String?,
    titulo: String,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(coverUrl)
            .crossfade(true)
            .build(),
        contentDescription = "Portada de $titulo",
        placeholder = painterResource(R.drawable.nocover),
        error = painterResource(R.drawable.nocover),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(8.dp))
    )
}
