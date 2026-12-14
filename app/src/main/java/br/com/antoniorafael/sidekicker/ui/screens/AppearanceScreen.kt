@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package br.com.antoniorafael.sidekicker.ui.screens

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import br.com.antoniorafael.sidekicker.data.FavoritesSort
import br.com.antoniorafael.sidekicker.data.VibrationStrength
import br.com.antoniorafael.sidekicker.overlay.Haptics
import androidx.compose.ui.platform.LocalContext
import br.com.antoniorafael.sidekicker.ui.components.ColorPickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WidthNormal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.antoniorafael.sidekicker.MainViewModel
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.data.AccentPalette
import br.com.antoniorafael.sidekicker.data.Side
import br.com.antoniorafael.sidekicker.data.SidebarSettings
import br.com.antoniorafael.sidekicker.data.ThemeMode
import br.com.antoniorafael.sidekicker.ui.components.ScreenHeader
import br.com.antoniorafael.sidekicker.ui.components.ScreenList
import br.com.antoniorafael.sidekicker.ui.components.SectionCard
import br.com.antoniorafael.sidekicker.ui.components.SettingRow
import br.com.antoniorafael.sidekicker.ui.components.SliderRow
import br.com.antoniorafael.sidekicker.ui.components.SwitchRow
import br.com.antoniorafael.sidekicker.ui.screen
import kotlin.math.roundToInt

@Composable
fun AppearanceScreen(vm: MainViewModel, padding: PaddingValues, wide: Boolean) {
    val saved by vm.settings.collectAsStateWithLifecycle()
    // Prévia local: reflete os sliders em tempo real antes de gravar.
    var preview by remember { mutableStateOf<SidebarSettings?>(null) }
    val shown = preview ?: saved

    fun commit(t: (SidebarSettings) -> SidebarSettings) {
        preview = null
        vm.update(t)
    }

    ScreenList(padding.screen()) {
        item { ScreenHeader(stringResource(R.string.look_title), stringResource(R.string.look_subtitle)) }

        if (wide) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(Modifier.width(220.dp)) { PreviewCard(shown) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HandleCard(shown, { preview = it }, ::commit)
                    }
                }
            }
        } else {
            item { PreviewCard(shown) }
            item { HandleCard(shown, { preview = it }, ::commit) }
        }
        item { PanelCardSettings(shown, ::commit) }
        item { ThemeCard(shown, ::commit) }
    }
}

@Composable
private fun PreviewCard(s: SidebarSettings) {
    SectionCard(title = stringResource(R.string.look_preview)) {
        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
            PhonePreview(s, Modifier.widthIn(max = 180.dp).fillMaxWidth())
        }
    }
}

@Composable
private fun PhonePreview(s: SidebarSettings, modifier: Modifier = Modifier) {
    val frame = MaterialTheme.colorScheme.outline
    val screen = MaterialTheme.colorScheme.surfaceContainerHighest
    val tile = MaterialTheme.colorScheme.outlineVariant
    val accent = Color(s.accent)
    Canvas(modifier.aspectRatio(9f / 18.5f)) {
        val r = size.width * 0.12f
        drawRoundRect(screen, cornerRadius = CornerRadius(r, r))
        drawRoundRect(
            frame, cornerRadius = CornerRadius(r, r),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()),
        )
        // Grade de "apps" de fundo
        val cols = 4
        val pad = size.width * 0.12f
        val cell = (size.width - pad * 2) / cols
        for (row in 0 until 5) for (c in 0 until cols) {
            val cx = pad + cell * c + cell / 2
            val cy = size.height * 0.16f + row * cell * 1.15f
            drawCircle(tile, radius = cell * 0.26f, center = Offset(cx, cy))
        }
        // Alça
        val scale = size.height / 800f
        val h = (s.handleHeightDp * scale * 1.6f).coerceAtMost(size.height * 0.8f)
        val w = (s.handleWidthDp * scale * 0.7f).coerceIn(4.dp.toPx(), size.width * 0.2f)
        val top = (size.height - h) * s.handlePosition
        val x = if (s.side == Side.RIGHT) size.width - w - 3.dp.toPx() else 3.dp.toPx()
        drawRoundRect(
            accent.copy(alpha = s.handleOpacity.coerceAtLeast(0.12f)),
            topLeft = Offset(x, top),
            size = Size(w, h),
            cornerRadius = CornerRadius(w / 2, w / 2),
        )
    }
}

@Composable
private fun HandleCard(
    s: SidebarSettings,
    onPreview: (SidebarSettings) -> Unit,
    commit: ((SidebarSettings) -> SidebarSettings) -> Unit,
) {
    SectionCard(title = stringResource(R.string.look_handle)) {
        SettingRow(Icons.Rounded.SwapHoriz, stringResource(R.string.look_side))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
            listOf(Side.LEFT to R.string.side_left, Side.RIGHT to R.string.side_right).forEachIndexed { i, (side, label) ->
                SegmentedButton(
                    selected = s.side == side,
                    onClick = { commit { it.copy(side = side) } },
                    shape = SegmentedButtonDefaults.itemShape(i, 2),
                ) { Text(stringResource(label)) }
            }
        }
        SliderRow(
            Icons.Rounded.SwapVert, stringResource(R.string.look_position),
            value = s.handlePosition, range = 0f..1f,
            format = { "${(it * 100).roundToInt()}%" },
            onPreview = { v -> onPreview(s.copy(handlePosition = v)) },
            onCommit = { v -> commit { it.copy(handlePosition = v) } },
        )
        SliderRow(
            Icons.Rounded.Height, stringResource(R.string.look_height),
            value = s.handleHeightDp.toFloat(), range = 60f..360f,
            format = { "${it.roundToInt()} dp" },
            onPreview = { v -> onPreview(s.copy(handleHeightDp = v.roundToInt())) },
            onCommit = { v -> commit { it.copy(handleHeightDp = v.roundToInt()) } },
        )
        SliderRow(
            Icons.Rounded.WidthNormal, stringResource(R.string.look_width),
            value = s.handleWidthDp.toFloat(), range = 8f..40f,
            format = { "${it.roundToInt()} dp" },
            onPreview = { v -> onPreview(s.copy(handleWidthDp = v.roundToInt())) },
            onCommit = { v -> commit { it.copy(handleWidthDp = v.roundToInt()) } },
        )
        SliderRow(
            Icons.Rounded.Opacity, stringResource(R.string.look_opacity),
            value = s.handleOpacity, range = 0f..1f,
            format = { "${(it * 100).roundToInt()}%" },
            onPreview = { v -> onPreview(s.copy(handleOpacity = v)) },
            onCommit = { v -> commit { it.copy(handleOpacity = v) } },
        )
        SettingRow(Icons.Rounded.ColorLens, stringResource(R.string.look_color))
        var picker by remember { mutableStateOf(false) }
        FlowRow(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Cor personalizada atual (fora da paleta) aparece primeiro.
            val colors = if (s.accent in AccentPalette) AccentPalette else listOf(s.accent) + AccentPalette
            colors.forEach { c ->
                ColorSwatch(Color(c), selected = s.accent == c) { commit { it.copy(accent = c) } }
            }
            // Abre o seletor de espectro
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.sweepGradient((0..6).map { Color.hsv(it * 60f % 360f, 0.85f, 1f) }))
                    .clickable { picker = true },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Add, stringResource(R.string.look_custom_color),
                        tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        if (picker) {
            ColorPickerDialog(
                initial = s.accent,
                onDismiss = { picker = false },
                onPick = { c -> picker = false; commit { it.copy(accent = c) } },
            )
        }
    }
}

@Composable
private fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val outline = MaterialTheme.colorScheme.outlineVariant
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface else outline,
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                Icons.Rounded.Check, null,
                tint = if (color.luminance() > 0.5f) Color.Black else Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun PanelCardSettings(s: SidebarSettings, commit: ((SidebarSettings) -> SidebarSettings) -> Unit) {
    SectionCard(title = stringResource(R.string.look_panel)) {
        SliderRow(
            Icons.Rounded.ViewModule, stringResource(R.string.look_columns),
            value = s.columns.toFloat(), range = 3f..6f, steps = 2,
            format = { it.roundToInt().toString() },
            onCommit = { v -> commit { it.copy(columns = v.roundToInt()) } },
        )
        SettingRow(Icons.Rounded.SortByAlpha, stringResource(R.string.look_fav_order), stringResource(R.string.look_fav_order_desc))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
            val options = listOf(
                FavoritesSort.ALPHABETICAL to R.string.fav_order_az,
                FavoritesSort.CUSTOM to R.string.fav_order_custom,
            )
            options.forEachIndexed { i, (sort, label) ->
                SegmentedButton(
                    selected = s.favoritesSort == sort,
                    onClick = { commit { it.copy(favoritesSort = sort) } },
                    shape = SegmentedButtonDefaults.itemShape(i, options.size),
                ) { Text(stringResource(label)) }
            }
        }
        Spacer(Modifier.height(6.dp))
        SwitchRow(Icons.AutoMirrored.Rounded.Label, stringResource(R.string.look_labels), null, s.showLabels) { v ->
            commit { it.copy(showLabels = v) }
        }
        SwitchRow(Icons.Rounded.TouchApp, stringResource(R.string.look_tap_open), stringResource(R.string.look_tap_open_desc), s.openOnTap) { v ->
            commit { it.copy(openOnTap = v) }
        }
        val context = LocalContext.current
        val haptics = remember(context) { Haptics(context) }
        SwitchRow(Icons.Rounded.Vibration, stringResource(R.string.look_haptics), stringResource(R.string.look_haptics_desc), s.haptics) { v ->
            commit { it.copy(haptics = v) }
            if (v) haptics.click(s.vibrationStrength)
        }
        if (s.haptics) {
            // Ao tocar numa opção, o celular vibra com aquela força (prévia).
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 8.dp)) {
                val options = listOf(
                    VibrationStrength.LIGHT to R.string.vibration_light,
                    VibrationStrength.MEDIUM to R.string.vibration_medium,
                    VibrationStrength.STRONG to R.string.vibration_strong,
                )
                options.forEachIndexed { i, (strength, label) ->
                    SegmentedButton(
                        selected = s.vibrationStrength == strength,
                        onClick = {
                            haptics.click(strength)
                            commit { it.copy(vibrationStrength = strength) }
                        },
                        shape = SegmentedButtonDefaults.itemShape(i, options.size),
                    ) { Text(stringResource(label)) }
                }
            }
        }
        SwitchRow(Icons.Rounded.ScreenRotation, stringResource(R.string.look_hide_landscape), null, s.hideInLandscape) { v ->
            commit { it.copy(hideInLandscape = v) }
        }
        SwitchRow(
            Icons.Rounded.Fullscreen,
            stringResource(R.string.look_hide_fullscreen),
            stringResource(R.string.look_hide_fullscreen_hint),
            s.hideInFullscreen,
        ) { v ->
            commit { it.copy(hideInFullscreen = v) }
        }
    }
}

@Composable
private fun ThemeCard(s: SidebarSettings, commit: ((SidebarSettings) -> SidebarSettings) -> Unit) {
    SectionCard(title = stringResource(R.string.look_theme)) {
        SettingRow(Icons.Rounded.Brightness6, stringResource(R.string.look_theme_mode))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
            val options = listOf(
                ThemeMode.SYSTEM to R.string.theme_system,
                ThemeMode.LIGHT to R.string.theme_light,
                ThemeMode.DARK to R.string.theme_dark,
            )
            options.forEachIndexed { i, (mode, label) ->
                SegmentedButton(
                    selected = s.themeMode == mode,
                    onClick = { commit { it.copy(themeMode = mode) } },
                    shape = SegmentedButtonDefaults.itemShape(i, options.size),
                ) { Text(stringResource(label)) }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Spacer(Modifier.height(6.dp))
            SwitchRow(
                Icons.Rounded.Wallpaper, stringResource(R.string.look_dynamic),
                stringResource(R.string.look_dynamic_desc), s.dynamicColor,
            ) { v -> commit { it.copy(dynamicColor = v) } }
        }
    }
}
