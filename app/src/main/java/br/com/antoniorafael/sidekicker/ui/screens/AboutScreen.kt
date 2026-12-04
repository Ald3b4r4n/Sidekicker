package br.com.antoniorafael.sidekicker.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.antoniorafael.sidekicker.BuildConfig
import br.com.antoniorafael.sidekicker.MainViewModel
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.UpdateUi
import br.com.antoniorafael.sidekicker.data.Changelog
import br.com.antoniorafael.sidekicker.data.UpdateChecker
import br.com.antoniorafael.sidekicker.data.UpdateResult
import br.com.antoniorafael.sidekicker.ui.components.BrandMark
import br.com.antoniorafael.sidekicker.ui.components.ScreenList
import br.com.antoniorafael.sidekicker.ui.components.SectionCard
import br.com.antoniorafael.sidekicker.ui.components.SettingRow
import br.com.antoniorafael.sidekicker.ui.screen
import br.com.antoniorafael.sidekicker.ui.theme.BrandGradient

private const val DEV_SITE = "https://www.antoniorafael.com.br/"
private const val COMPANY_SITE = "https://www.arsoftwaredevelopment.com.br/"

@Composable
fun AboutScreen(vm: MainViewModel, padding: PaddingValues) {
    val context = LocalContext.current
    val update by vm.update.collectAsStateWithLifecycle()
    val open: (String) -> Unit = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    ScreenList(padding.screen()) {
        // Cartão do app + versão
        item {
            SectionCard {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BrandMark(72.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
                    Text(
                        stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.about_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    UpdateBlock(update, onCheck = vm::checkForUpdates, open = open)
                }
            }
        }

        // Desenvolvedor
        item {
            SectionCard(title = stringResource(R.string.about_developer)) {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape).background(BrandGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("AR", color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Antônio Rafael", style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(R.string.about_dev_role),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Text(
                    stringResource(R.string.about_dev_bio),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
                SettingRow(
                    Icons.Rounded.Language, stringResource(R.string.about_dev_site), "antoniorafael.com.br",
                    onClick = { open(DEV_SITE) },
                )
                SettingRow(
                    Icons.Rounded.Business, "AR Software Development", "arsoftwaredevelopment.com.br",
                    onClick = { open(COMPANY_SITE) },
                )
                Text(
                    stringResource(R.string.about_company_bio),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 74.dp, end = 20.dp, bottom = 6.dp),
                )
            }
        }

        // Projeto
        item {
            SectionCard(title = stringResource(R.string.about_project)) {
                SettingRow(
                    Icons.Rounded.Code, stringResource(R.string.about_source), "github.com/${BuildConfig.GITHUB_REPO}",
                    onClick = { open(UpdateChecker.REPO_URL) },
                )
                SettingRow(
                    Icons.Rounded.NewReleases, stringResource(R.string.about_all_releases), null,
                    onClick = { open(UpdateChecker.RELEASES_URL) },
                )
                SettingRow(Icons.Rounded.Shield, stringResource(R.string.about_privacy), stringResource(R.string.about_privacy_desc))
            }
        }

        // Histórico de versões
        item {
            SectionCard(title = stringResource(R.string.about_versions)) {
                Changelog.forEachIndexed { index, release ->
                    if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                    Row(
                        Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("v${release.version}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.weight(1f))
                        if (release.version == BuildConfig.VERSION_NAME.substringBefore('-')) {
                            Text(
                                stringResource(R.string.about_installed),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(release.date, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    release.notes().forEach { note ->
                        Row(Modifier.padding(start = 54.dp, end = 20.dp, top = 2.dp, bottom = 2.dp)) {
                            Text("•", color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(note, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        item {
            Text(
                stringResource(R.string.about_footer),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun UpdateBlock(update: UpdateUi, onCheck: () -> Unit, open: (String) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (update) {
            UpdateUi.Idle -> OutlinedButton(onClick = onCheck) {
                Icon(Icons.Rounded.SystemUpdate, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.about_check_updates))
            }
            UpdateUi.Checking -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.about_checking))
            }
            is UpdateUi.Done -> when (val r = update.result) {
                is UpdateResult.Available -> {
                    Text(
                        stringResource(R.string.about_update_available, r.release.version),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Button(onClick = { open(r.release.apkUrl ?: r.release.pageUrl) }) {
                        Icon(Icons.Rounded.Download, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.about_download))
                    }
                }
                UpdateResult.UpToDate -> {
                    Text(stringResource(R.string.about_up_to_date), color = MaterialTheme.colorScheme.tertiary)
                    OutlinedButton(onClick = onCheck) { Text(stringResource(R.string.about_check_again)) }
                }
                is UpdateResult.Failed -> {
                    Text(stringResource(R.string.about_update_failed), color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = onCheck) { Text(stringResource(R.string.about_check_again)) }
                }
            }
        }
    }
}
