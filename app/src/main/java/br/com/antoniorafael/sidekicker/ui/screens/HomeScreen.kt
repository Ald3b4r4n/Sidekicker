package br.com.antoniorafael.sidekicker.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.antoniorafael.sidekicker.MainViewModel
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.UpdateUi
import br.com.antoniorafael.sidekicker.data.UpdateResult
import br.com.antoniorafael.sidekicker.ui.components.UpdatePanel
import br.com.antoniorafael.sidekicker.ui.Dest
import br.com.antoniorafael.sidekicker.ui.components.BrandMark
import br.com.antoniorafael.sidekicker.ui.components.IconBadge
import br.com.antoniorafael.sidekicker.ui.components.ScreenList
import br.com.antoniorafael.sidekicker.ui.components.SectionCard
import br.com.antoniorafael.sidekicker.ui.components.SettingRow
import br.com.antoniorafael.sidekicker.ui.screen
import br.com.antoniorafael.sidekicker.ui.theme.BrandGradient

@Composable
fun HomeScreen(vm: MainViewModel, padding: PaddingValues, onNavigate: (Dest) -> Unit) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val perms by vm.permissions.collectAsStateWithLifecycle()
    val running by vm.serviceRunning.collectAsStateWithLifecycle()

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.refreshPermissions()
    }
    val openOverlaySettings = {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")),
        )
    }

    val update by vm.update.collectAsStateWithLifecycle()
    val available = ((update as? UpdateUi.Done)?.result as? UpdateResult.Available)?.release

    ScreenList(padding.screen()) {
        if (available != null) {
            item { UpdatePanel(available) }
        }
        item {
            HeroCard(
                active = settings.enabled && running,
                canEnable = perms.overlay,
                onToggle = { on ->
                    if (on && !perms.overlay) openOverlaySettings() else vm.setEnabled(on)
                },
            )
        }

        if (settings.enabled && running) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilledTonalButton(onClick = vm::openPanelNow, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.OpenInFull, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.home_open_now))
                    }
                    FilledTonalButton(onClick = { onNavigate(Dest.APPS) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Star, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.home_pick_favorites))
                    }
                }
            }
        }

        item {
            SectionCard(title = stringResource(R.string.home_permissions)) {
                PermissionRow(
                    icon = Icons.Rounded.Layers,
                    title = stringResource(R.string.perm_overlay),
                    subtitle = stringResource(R.string.perm_overlay_desc),
                    granted = perms.overlay,
                    required = true,
                    onClick = openOverlaySettings,
                )
                PermissionRow(
                    icon = Icons.Rounded.Notifications,
                    title = stringResource(R.string.perm_notifications),
                    subtitle = stringResource(R.string.perm_notifications_desc),
                    granted = perms.notifications,
                    required = false,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            context.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                            )
                        }
                    },
                )
                PermissionRow(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = stringResource(R.string.perm_battery),
                    subtitle = stringResource(R.string.perm_battery_desc),
                    granted = perms.batteryUnrestricted,
                    required = false,
                    onClick = { requestBatteryExemption(context) },
                )
                if (isXiaomi) {
                    // O HyperOS não informa aos apps se isto está ligado, então o atalho fica sempre visível.
                    SettingRow(
                        Icons.Rounded.RestartAlt,
                        stringResource(R.string.perm_autostart),
                        stringResource(R.string.perm_autostart_desc),
                        onClick = { openAutostartSettings(context) },
                    ) {
                        Button(
                            onClick = { openAutostartSettings(context) },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        ) { Text(stringResource(R.string.action_open)) }
                    }
                }
            }
        }

        item {
            SectionCard(title = stringResource(R.string.home_how_to)) {
                SettingRow(Icons.Rounded.Swipe, stringResource(R.string.how_swipe), stringResource(R.string.how_swipe_desc))
                SettingRow(Icons.Rounded.TouchApp, stringResource(R.string.how_hold_app), stringResource(R.string.how_hold_app_desc))
                SettingRow(Icons.Rounded.PanTool, stringResource(R.string.how_move_handle), stringResource(R.string.how_move_handle_desc))
                SettingRow(Icons.Rounded.NotificationsOff, stringResource(R.string.how_overlay_notice), stringResource(R.string.how_overlay_notice_desc))
            }
        }
    }
}

/**
 * Abre o diálogo do sistema "Permitir que o app seja executado sempre em segundo plano?",
 * que é o que liga isIgnoringBatteryOptimizations. Chaves próprias de fabricantes
 * (ex.: "Permitir uso em segundo plano" do ColorOS) não alteram esse estado.
 * Se o diálogo não existir no aparelho, cai na lista de otimização de bateria.
 */
@SuppressLint("BatteryLife")
private fun requestBatteryExemption(context: Context) {
    val direct = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        Uri.parse("package:${context.packageName}"),
    )
    val opened = runCatching { context.startActivity(direct) }.isSuccess
    if (!opened) {
        runCatching { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
    }
}

private val isXiaomi = Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true)

/** Tela "Início automático" do HyperOS/MIUI; se ela não existir, abre os dados do app. */
private fun openAutostartSettings(context: Context) {
    val autostart = Intent().setComponent(
        ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
    )
    if (runCatching { context.startActivity(autostart) }.isSuccess) return
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")),
        )
    }
}

@Composable
private fun HeroCard(active: Boolean, canEnable: Boolean, onToggle: (Boolean) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(BrandGradient)
            .padding(22.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) { BrandMark(40.dp) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    Text(
                        stringResource(R.string.tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.18f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (active) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.5f)),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(if (active) R.string.status_active else R.string.status_inactive),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        stringResource(
                            when {
                                active -> R.string.status_active_desc
                                canEnable -> R.string.status_inactive_desc
                                else -> R.string.status_needs_permission
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
                Switch(
                    checked = active,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF5B3FE0),
                        checkedTrackColor = Color.White,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.White.copy(alpha = 0.25f),
                        uncheckedBorderColor = Color.White.copy(alpha = 0.6f),
                    ),
                )
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    required: Boolean,
    onClick: () -> Unit,
) {
    SettingRow(
        icon = icon,
        title = title + if (required) " *" else "",
        subtitle = subtitle,
        onClick = if (granted) null else onClick,
    ) {
        if (granted) {
            IconBadge(Icons.Rounded.CheckCircle, tint = Color(0xFF10B981))
        } else {
            Button(
                onClick = onClick,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            ) { Text(stringResource(R.string.action_allow)) }
        }
    }
}
