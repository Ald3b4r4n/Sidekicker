@file:OptIn(ExperimentalFoundationApi::class)

package br.com.antoniorafael.sidekicker.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.data.AppEntry
import br.com.antoniorafael.sidekicker.data.Side
import br.com.antoniorafael.sidekicker.data.SidebarSettings
import br.com.antoniorafael.sidekicker.data.orderedFavorites
import br.com.antoniorafael.sidekicker.sidekicker
import br.com.antoniorafael.sidekicker.ui.components.AppIcon
import br.com.antoniorafael.sidekicker.ui.components.BrandMark
import br.com.antoniorafael.sidekicker.ui.theme.SidekickerTheme
import java.text.Normalizer

private enum class PanelTab { FAVORITES, ALL }

@Composable
fun SidebarPanel(
    visibleState: MutableTransitionState<Boolean>,
    settings: SidebarSettings,
    session: Int,
    onLaunch: (AppEntry) -> Unit,
    onToggleFavorite: (AppEntry) -> Unit,
    onAppInfo: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    onClosed: () -> Unit,
) {
    // Remove a janela quando a animação de saída termina.
    LaunchedEffect(visibleState.currentState, visibleState.isIdle) {
        if (visibleState.isIdle && !visibleState.currentState && !visibleState.targetState) onClosed()
    }

    SidekickerTheme(settings.themeMode, settings.dynamicColor) {
        val right = settings.side == Side.RIGHT
        Box(Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visibleState = visibleState,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(160)),
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.38f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss,
                        ),
                )
            }
            AnimatedVisibility(
                visibleState = visibleState,
                modifier = Modifier
                    .align(if (right) Alignment.CenterEnd else Alignment.CenterStart)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                enter = slideInHorizontally(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) {
                    if (right) it else -it
                } + fadeIn(tween(140)) + scaleIn(initialScale = 0.96f),
                exit = slideOutHorizontally(tween(180)) { if (right) it else -it } +
                    fadeOut(tween(160)) + scaleOut(targetScale = 0.97f),
            ) {
                PanelCard(settings, session, onLaunch, onToggleFavorite, onAppInfo, onOpenSettings, onDismiss)
            }
        }
    }
}

@Composable
private fun PanelCard(
    settings: SidebarSettings,
    session: Int,
    onLaunch: (AppEntry) -> Unit,
    onToggleFavorite: (AppEntry) -> Unit,
    onAppInfo: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val repo = context.sidekicker.apps
    val apps by repo.apps.collectAsState()
    val loaded by repo.loaded.collectAsState()
    val config = LocalConfiguration.current

    val byKey = remember(apps) { apps.associateBy { it.key } }
    val favorites = remember(apps, settings.favorites, settings.favoritesSort) { settings.orderedFavorites(byKey) }
    val favoriteKeys = remember(settings.favorites) { settings.favorites.toSet() }

    var query by remember(session) { mutableStateOf("") }
    var tab by remember(session) {
        mutableStateOf(if (settings.favorites.isNotEmpty()) PanelTab.FAVORITES else PanelTab.ALL)
    }

    val cellWidth = if (settings.showLabels) 78 else 66
    val maxWidth = (config.screenWidthDp * 0.9f).toInt()
    val panelWidth = (settings.columns * cellWidth + 28).coerceAtMost(maxWidth)
    val accent = Color(settings.accent)

    val shown = remember(apps, favorites, tab, query) {
        val q = query.normalized()
        when {
            q.isNotEmpty() -> apps.filter { it.label.normalized().contains(q) || it.packageName.contains(q) }
            tab == PanelTab.FAVORITES -> favorites
            else -> apps
        }
    }

    Surface(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .width(panelWidth.dp)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.97f),
        tonalElevation = 6.dp,
        shadowElevation = 18.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        ),
    ) {
        Column(Modifier.padding(top = 14.dp)) {
            // Cabeçalho
            Row(
                Modifier.padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandMark(26.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, stringResource(R.string.panel_settings))
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.panel_close))
                }
            }

            // Busca
            SearchField(
                value = query,
                onValueChange = { query = it },
                onSubmit = { shown.firstOrNull()?.let(onLaunch) },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )

            // Abas
            if (query.isEmpty()) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TabPill(
                        text = stringResource(R.string.panel_tab_favorites, favorites.size),
                        icon = { Icon(Icons.Rounded.Star, null, Modifier.size(16.dp)) },
                        selected = tab == PanelTab.FAVORITES,
                        accent = accent,
                        onClick = { tab = PanelTab.FAVORITES },
                        modifier = Modifier.weight(1f),
                    )
                    TabPill(
                        text = stringResource(R.string.panel_tab_all, apps.size),
                        icon = { Icon(Icons.Rounded.Apps, null, Modifier.size(16.dp)) },
                        selected = tab == PanelTab.ALL,
                        accent = accent,
                        onClick = { tab = PanelTab.ALL },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Box(Modifier.weight(1f)) {
                if (shown.isEmpty()) {
                    EmptyState(
                        text = when {
                            !loaded -> stringResource(R.string.panel_loading)
                            query.isNotEmpty() -> stringResource(R.string.panel_no_results)
                            else -> stringResource(R.string.panel_no_favorites)
                        },
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(settings.columns),
                        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(shown, key = { it.key }) { app ->
                            AppTile(
                                app = app,
                                showLabel = settings.showLabels,
                                isFavorite = app.key in favoriteKeys,
                                showStar = tab == PanelTab.ALL || query.isNotEmpty(),
                                accent = accent,
                                onClick = { onLaunch(app) },
                                onToggleFavorite = { onToggleFavorite(app) },
                                onAppInfo = { onAppInfo(app) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }

            Text(
                stringResource(R.string.panel_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(colors.surfaceContainerHighest)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    stringResource(R.string.panel_search_hint),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { focus.clearFocus(); onSubmit() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            Icon(
                Icons.Rounded.Close,
                stringResource(R.string.action_clear),
                tint = colors.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .clickable { onValueChange("") },
            )
        }
    }
}

@Composable
private fun TabPill(
    text: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val bg = if (selected) accent.copy(alpha = 0.18f) else Color.Transparent
    val fg = if (selected) colors.onSurface else colors.onSurfaceVariant
    Row(
        modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(1.dp, if (selected) accent.copy(alpha = 0.55f) else colors.outlineVariant, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides if (selected) accent else fg,
        ) { icon() }
        Spacer(Modifier.width(6.dp))
        Text(text, color = fg, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppTile(
    app: AppEntry,
    showLabel: Boolean,
    isFavorite: Boolean,
    showStar: Boolean,
    accent: Color,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAppInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var menu by remember { mutableStateOf(false) }
    Box(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        menu = true
                    },
                )
                .padding(vertical = 8.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box {
                AppIcon(app, 48.dp)
                if (showStar && isFavorite) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Star, null, tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                }
            }
            if (showLabel) {
                Spacer(Modifier.height(6.dp))
                Text(
                    app.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        // Popup não focável: senão a janela do painel perde o foco e fecha.
        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            properties = androidx.compose.ui.window.PopupProperties(focusable = false),
        ) {
            DropdownMenuItem(
                text = {
                    Text(stringResource(if (isFavorite) R.string.menu_unfavorite else R.string.menu_favorite))
                },
                onClick = { menu = false; onToggleFavorite() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_app_info)) },
                onClick = { menu = false; onAppInfo() },
            )
        }
    }
}

@Composable
private fun EmptyState(text: String) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun String.normalized(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
