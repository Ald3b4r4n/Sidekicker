package br.com.antoniorafael.sidekicker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.antoniorafael.sidekicker.MainViewModel
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.data.AppEntry
import br.com.antoniorafael.sidekicker.data.FavoritesSort
import br.com.antoniorafael.sidekicker.data.orderedFavorites
import br.com.antoniorafael.sidekicker.ui.components.AppIcon
import br.com.antoniorafael.sidekicker.ui.components.ScreenHeader
import br.com.antoniorafael.sidekicker.ui.components.ScreenList
import br.com.antoniorafael.sidekicker.ui.screen
import br.com.antoniorafael.sidekicker.ui.theme.SectionLabel
import java.text.Normalizer

@Composable
fun AppsScreen(vm: MainViewModel, padding: PaddingValues) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val apps by vm.apps.collectAsStateWithLifecycle()
    val loaded by vm.appsLoaded.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    val byKey = remember(apps) { apps.associateBy { it.key } }
    val favorites = remember(apps, settings.favorites, settings.favoritesSort) { settings.orderedFavorites(byKey) }
    val manualOrder = settings.favoritesSort == FavoritesSort.CUSTOM
    val favKeys = remember(settings.favorites) { settings.favorites.toSet() }
    val filtered = remember(apps, query) {
        val q = query.norm()
        if (q.isEmpty()) apps else apps.filter { it.label.norm().contains(q) || it.packageName.contains(q) }
    }

    ScreenList(padding.screen()) {
        item {
            ScreenHeader(stringResource(R.string.apps_title), stringResource(R.string.apps_subtitle))
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.panel_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, stringResource(R.string.action_clear)) }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            )
        }

        if (query.isEmpty() && favorites.isNotEmpty()) {
            item { Label(stringResource(R.string.apps_favorites_section, favorites.size)) }
            items(favorites, key = { "fav-" + it.key }) { app ->
                val index = favorites.indexOf(app)
                AppRow(
                    app = app,
                    modifier = Modifier.animateItem(),
                    trailing = {
                        if (manualOrder) {
                            IconButton(onClick = { vm.moveFavorite(app.key, -1) }, enabled = index > 0) {
                                Icon(Icons.Rounded.KeyboardArrowUp, stringResource(R.string.action_move_up))
                            }
                            IconButton(onClick = { vm.moveFavorite(app.key, 1) }, enabled = index < favorites.lastIndex) {
                                Icon(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.action_move_down))
                            }
                        }
                        IconButton(onClick = { vm.toggleFavorite(app.key) }) {
                            Icon(Icons.Rounded.Close, stringResource(R.string.menu_unfavorite))
                        }
                    },
                )
            }
        }

        item { Label(stringResource(R.string.apps_all_section, filtered.size)) }

        if (!loaded) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        items(filtered, key = { it.key }) { app ->
            val fav = app.key in favKeys
            AppRow(
                app = app,
                onClick = { vm.toggleFavorite(app.key) },
                trailing = {
                    IconButton(onClick = { vm.toggleFavorite(app.key) }) {
                        Icon(
                            if (fav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            stringResource(if (fav) R.string.menu_unfavorite else R.string.menu_favorite),
                            tint = if (fav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text.uppercase(),
        style = SectionLabel,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
    )
}

@Composable
private fun AppRow(
    app: AppEntry,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(app, 40.dp)
        Spacer(Modifier.width(14.dp))
        Text(
            app.label,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (app.isWorkProfile) {
            Icon(
                Icons.Rounded.Work,
                stringResource(R.string.apps_work_profile),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp).size(18.dp),
            )
        }
        trailing()
    }
}

private fun String.norm(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
