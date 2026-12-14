package br.com.antoniorafael.sidekicker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.data.ReleaseInfo
import br.com.antoniorafael.sidekicker.data.UpdateDownloads
import br.com.antoniorafael.sidekicker.data.UpdateInstaller
import br.com.antoniorafael.sidekicker.sidekicker
import java.util.Locale

/** Baixa, confere e instala a nova versão sem sair do app. O download continua fora desta tela. */
@Composable
fun UpdatePanel(release: ReleaseInfo, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val installer = remember(context) { context.sidekicker.updateInstaller }
    val downloads = remember(context) { context.sidekicker.updateDownloads }
    val current by downloads.state.collectAsStateWithLifecycle()
    // Estado de outra versão (ex.: download antigo) não vale para esta release.
    val state = current.takeIf {
        when (it) {
            UpdateDownloads.State.Idle -> true
            is UpdateDownloads.State.Downloading -> it.version == release.version
            is UpdateDownloads.State.Verifying -> it.version == release.version
            is UpdateDownloads.State.Ready -> it.version == release.version
            is UpdateDownloads.State.Failed -> it.version == release.version
        }
    } ?: UpdateDownloads.State.Idle
    var canInstall by remember { mutableStateOf(installer.canInstall()) }

    // Volta das configurações (ou do segundo plano): confere a permissão de novo.
    LifecycleResumeEffect(Unit) {
        canInstall = installer.canInstall()
        onPauseOrDispose { }
    }

    // Download concluído e conferido: abre o instalador uma vez.
    LaunchedEffect(state, canInstall) {
        val ready = state as? UpdateDownloads.State.Ready ?: return@LaunchedEffect
        if (canInstall && downloads.autoInstalled != ready.version) {
            downloads.autoInstalled = ready.version
            runCatching { installer.install(ready.apk) }
        }
    }

    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.NewReleases, null, tint = colors.primary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.about_update_available, release.version),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val size = release.apkSize.takeIf { it > 0 }?.let {
                        " · " + stringResource(
                            R.string.update_size,
                            String.format(Locale.getDefault(), "%.1f", it / 1_048_576f),
                        )
                    }.orEmpty()
                    Text(
                        stringResource(R.string.update_body) + size,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                    )
                }
            }

            when (val s = state) {
                UpdateDownloads.State.Idle -> PrimaryButton(
                    stringResource(R.string.update_install), Icons.Rounded.Download,
                    enabled = release.apkUrl != null, onClick = { downloads.start(release) },
                )
                is UpdateDownloads.State.Downloading, is UpdateDownloads.State.Verifying -> {
                    val progress = (s as? UpdateDownloads.State.Downloading)?.progress
                    Text(
                        when {
                            s is UpdateDownloads.State.Verifying -> stringResource(R.string.update_verifying)
                            progress != null -> stringResource(R.string.update_downloading, (progress * 100).toInt())
                            else -> stringResource(R.string.update_downloading_unknown)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (progress != null) {
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                    if (s is UpdateDownloads.State.Downloading) {
                        Text(
                            stringResource(R.string.update_background_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                        )
                        TextButton(onClick = downloads::cancel) { Text(stringResource(R.string.update_cancel)) }
                    }
                }
                is UpdateDownloads.State.Ready -> if (!canInstall) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Security, null, Modifier.size(20.dp), tint = colors.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.update_permission_text), style = MaterialTheme.typography.bodyMedium)
                    }
                    PrimaryButton(
                        stringResource(R.string.update_permission_button), Icons.Rounded.InstallMobile,
                        onClick = installer::openInstallPermission,
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Verified, null, Modifier.size(18.dp), tint = Color(0xFF10B981))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.update_verified), style = MaterialTheme.typography.labelLarge)
                    }
                    Text(stringResource(R.string.update_ready), style = MaterialTheme.typography.bodyMedium)
                    PrimaryButton(
                        stringResource(R.string.update_install_now), Icons.Rounded.InstallMobile,
                        onClick = { runCatching { installer.install(s.apk) } },
                    )
                }
                is UpdateDownloads.State.Failed -> {
                    Text(
                        stringResource(
                            when (s.reason) {
                                UpdateInstaller.Reason.CHECKSUM -> R.string.update_fail_checksum
                                UpdateInstaller.Reason.WRONG_PACKAGE -> R.string.update_fail_package
                                UpdateInstaller.Reason.SIGNATURE -> R.string.update_fail_signature
                                UpdateInstaller.Reason.NOT_NEWER -> R.string.update_fail_not_newer
                                UpdateInstaller.Reason.NETWORK, UpdateInstaller.Reason.NO_APK -> R.string.update_fail_network
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.error,
                    )
                    PrimaryButton(stringResource(R.string.update_retry), Icons.Rounded.Refresh, onClick = { downloads.start(release) })
                }
            }
            TextButton(onClick = { uri.openUri(release.pageUrl) }) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.update_open_github))
            }
        }
    }
}

@Composable
private fun PrimaryButton(text: String, icon: ImageVector, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
        Icon(icon, null, Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}
