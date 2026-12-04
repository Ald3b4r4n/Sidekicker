package br.com.antoniorafael.sidekicker.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.data.AppEntry
import br.com.antoniorafael.sidekicker.sidekicker

/** Ícone do app carregado de forma assíncrona e mantido em cache. */
@Composable
fun AppIcon(entry: AppEntry, size: Dp, modifier: Modifier = Modifier) {
    val repo = LocalContext.current.sidekicker.apps
    val px = with(LocalDensity.current) { size.roundToPx() }
    val bitmap by produceState<ImageBitmap?>(repo.cachedIcon(entry.key, px), entry.key, px) {
        if (value == null) value = repo.icon(entry, px)
    }
    val bmp = bitmap
    if (bmp != null) {
        Image(bitmap = bmp, contentDescription = null, modifier = modifier.size(size))
    } else {
        Box(
            modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
    }
}

/** Marca do Sidekicker: quadrado arredondado com gradiente e um "S". */
@Composable
fun BrandMark(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(IconBackground),
        contentAlignment = Alignment.Center,
    ) {
        // Mesmo desenho do ícone adaptativo; o vetor tem 108 de área com o motivo em ~32..76.
        Image(
            painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.requiredSize(size * 1.55f),
        )
    }
}

/** Fundo do ícone (mesmo de ic_launcher_background). */
private val IconBackground = androidx.compose.ui.graphics.Brush.linearGradient(
    listOf(androidx.compose.ui.graphics.Color(0xFF2B3556), androidx.compose.ui.graphics.Color(0xFF0F1424)),
)
