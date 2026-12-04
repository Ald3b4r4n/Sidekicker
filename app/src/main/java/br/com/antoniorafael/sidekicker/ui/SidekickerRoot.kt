package br.com.antoniorafael.sidekicker.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.antoniorafael.sidekicker.MainViewModel
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.ui.components.BrandMark
import br.com.antoniorafael.sidekicker.ui.screens.AboutScreen
import br.com.antoniorafael.sidekicker.ui.screens.AppearanceScreen
import br.com.antoniorafael.sidekicker.ui.screens.AppsScreen
import br.com.antoniorafael.sidekicker.ui.screens.HomeScreen

enum class Dest(val icon: ImageVector, val label: Int) {
    HOME(Icons.Rounded.Home, R.string.nav_home),
    APPS(Icons.Rounded.Apps, R.string.nav_apps),
    LOOK(Icons.Rounded.Palette, R.string.nav_look),
    ABOUT(Icons.Rounded.Info, R.string.nav_about),
}

/** Navegação responsiva: barra inferior em celulares, trilho lateral em tablets/paisagem. */
@Composable
fun SidekickerRoot(vm: MainViewModel) {
    var dest by rememberSaveable { mutableStateOf(Dest.HOME) }
    val wide = LocalConfiguration.current.screenWidthDp >= 600

    val content: @Composable (PaddingValues) -> Unit = { padding ->
        AnimatedContent(
            targetState = dest,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "dest",
            modifier = Modifier.fillMaxSize(),
        ) { d ->
            when (d) {
                Dest.HOME -> HomeScreen(vm, padding, onNavigate = { dest = it })
                Dest.APPS -> AppsScreen(vm, padding)
                Dest.LOOK -> AppearanceScreen(vm, padding, wide)
                Dest.ABOUT -> AboutScreen(vm, padding)
            }
        }
    }

    if (wide) {
        Row(Modifier.fillMaxSize()) {
            NavigationRail(
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                header = {
                    Spacer(Modifier.height(8.dp))
                    BrandMark(40.dp)
                    Spacer(Modifier.height(16.dp))
                },
            ) {
                Dest.entries.forEach { d ->
                    NavigationRailItem(
                        selected = dest == d,
                        onClick = { dest = d },
                        icon = { Icon(d.icon, null) },
                        label = { Text(stringResource(d.label)) },
                    )
                }
            }
            Box(Modifier.weight(1f)) {
                Scaffold(containerColor = MaterialTheme.colorScheme.background) { content(it) }
            }
        }
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Dest.entries.forEach { d ->
                        NavigationBarItem(
                            selected = dest == d,
                            onClick = { dest = d },
                            icon = { Icon(d.icon, null) },
                            label = { Text(stringResource(d.label)) },
                        )
                    }
                }
            },
        ) { content(it) }
    }
}

/** Espaçamento padrão das telas, respeitando o Scaffold. */
fun PaddingValues.screen(): PaddingValues = PaddingValues(
    start = 20.dp,
    end = 20.dp,
    top = calculateTopPadding() + 16.dp,
    bottom = calculateBottomPadding() + 24.dp,
)
