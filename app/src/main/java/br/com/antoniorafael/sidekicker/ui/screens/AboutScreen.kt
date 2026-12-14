package br.com.antoniorafael.sidekicker.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.antoniorafael.sidekicker.BuildConfig
import br.com.antoniorafael.sidekicker.MainViewModel
import br.com.antoniorafael.sidekicker.R
import br.com.antoniorafael.sidekicker.UpdateUi
import br.com.antoniorafael.sidekicker.data.AppExit
import br.com.antoniorafael.sidekicker.data.Changelog
import br.com.antoniorafael.sidekicker.data.DiagnosticReport
import br.com.antoniorafael.sidekicker.data.ExitHistory
import br.com.antoniorafael.sidekicker.data.SidebarLogEntry
import br.com.antoniorafael.sidekicker.data.UpdateChecker
import br.com.antoniorafael.sidekicker.data.UpdateResult
import br.com.antoniorafael.sidekicker.sidekicker
import br.com.antoniorafael.sidekicker.ui.components.BrandMark
import br.com.antoniorafael.sidekicker.ui.components.ScreenList
import br.com.antoniorafael.sidekicker.ui.components.SectionCard
import br.com.antoniorafael.sidekicker.ui.components.SettingRow
import br.com.antoniorafael.sidekicker.ui.components.UpdatePanel
import br.com.antoniorafael.sidekicker.ui.screen
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

private const val DEV_GITHUB = "https://github.com/Ald3b4r4n"
private const val DEV_LINKEDIN = "https://www.linkedin.com/in/antonio-rafael-souza-cruz-de-noronha-249539111/"
private val Gold = Color(0xFFF5C76B)
private val DevGradient = Brush.verticalGradient(listOf(Color(0xFF5B3FD6), Color(0xFF0E3A6E)))
private const val DEV_SITE = "https://www.antoniorafael.com.br/"
private const val COMPANY_SITE = "https://www.arsoftwaredevelopment.com.br/"

@Composable
fun AboutScreen(vm: MainViewModel, padding: PaddingValues) {
    val context = LocalContext.current
    val update by vm.update.collectAsStateWithLifecycle()
    val exits = remember(context) { ExitHistory.recent(context) }
    val scope = rememberCoroutineScope()
    val activity by context.sidekicker.sidebarLog.entries.collectAsStateWithLifecycle()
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
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    UpdateBlock(update, onCheck = vm::checkForUpdates, open = open)
                }
            }
        }

        item { DeveloperCard(open) }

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

        item {
            SectionCard(title = stringResource(R.string.about_diagnostics)) {
                SettingRow(
                    Icons.Rounded.BugReport, stringResource(R.string.about_send_log), stringResource(R.string.about_send_log_desc),
                    onClick = {
                        scope.launch {
                            runCatching {
                                context.startActivity(Intent.createChooser(DiagnosticReport.shareIntent(context), null))
                            }.onFailure {
                                Toast.makeText(context, R.string.about_send_log_failed, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                )
            }
        }

        if (activity.isNotEmpty()) item { ActivityCard(context.sidekicker.sidebarLog.summary(activity)) }

        if (exits.isNotEmpty()) item { ExitsCard(exits) }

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
                textAlign = TextAlign.Center,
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
                is UpdateResult.Available -> UpdatePanel(r.release)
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

/** Seção do desenvolvedor, no mesmo formato do Vortex e do InstaTheft. */
@Composable
private fun DeveloperCard(open: (String) -> Unit) {
    SectionCard(title = stringResource(R.string.about_developer)) {
        Column(
            Modifier
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(DevGradient)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painterResource(R.drawable.about_photo),
                contentDescription = "Antônio Rafael",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(112.dp).clip(CircleShape).border(3.dp, Gold, CircleShape),
            )
            Spacer(Modifier.height(14.dp))
            Text("Antônio Rafael", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            Text(
                stringResource(R.string.about_dev_role),
                style = MaterialTheme.typography.titleMedium,
                color = Gold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.about_dev_company_role),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
        }
        Text(
            stringResource(R.string.about_dev_bio),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        )
        Text(
            stringResource(R.string.about_dev_bio_personal),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        )
        StackRow(
            Icons.Rounded.PhoneAndroid, "Android", stringResource(R.string.about_dev_android),
            listOf("Kotlin", "Jetpack Compose", "Flutter", "Dart", "Room"),
        )
        StackRow(
            Icons.Rounded.Computer, "Desktop", stringResource(R.string.about_dev_desktop),
            listOf("C++", "C#", "Python", "Kotlin", "Compose Multiplatform", "CMake"),
        )
        HorizontalDivider(Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        LinkRow(Icons.Rounded.Language, stringResource(R.string.about_dev_site), "antoniorafael.com.br") { open(DEV_SITE) }
        LinkRow(Icons.Rounded.Business, "A&R Software Development", "arsoftwaredevelopment.com.br") { open(COMPANY_SITE) }
        LinkRow(Icons.Rounded.Code, "GitHub", "github.com/Ald3b4r4n") { open(DEV_GITHUB) }
        LinkRow(Icons.Rounded.Work, "LinkedIn", "Antônio Rafael Souza Cruz de Noronha") { open(DEV_LINKEDIN) }
        Button(
            onClick = { open(COMPANY_SITE) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        ) { Text(stringResource(R.string.about_dev_hire)) }
    }
}

/** Por que o Android encerrou o app: ajuda a saber se foi falha, memória ou economia de bateria. */
@Composable
private fun ActivityCard(entries: List<SidebarLogEntry>) {
    SectionCard(title = stringResource(R.string.about_activity)) {
        Text(
            stringResource(R.string.about_activity_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        entries.forEach { entry ->
            val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(Date(entry.timestamp))
            SettingRow(Icons.Rounded.History, stringResource(entry.event.label), date)
        }
    }
}

@Composable
private fun ExitsCard(exits: List<AppExit>) {
    SectionCard(title = stringResource(R.string.about_exits)) {
        Text(
            stringResource(R.string.about_exits_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        exits.forEach { exit ->
            val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(exit.timestamp))
            SettingRow(
                Icons.Rounded.PowerSettingsNew,
                stringResource(exit.reason),
                listOfNotNull(date, exit.detail).joinToString(" · "),
            )
        }
    }
}

@Composable
private fun LinkRow(icon: ImageVector, title: String, host: String, onClick: () -> Unit) {
    SettingRow(icon, title, host, onClick = onClick) {
        Icon(
            Icons.AutoMirrored.Rounded.OpenInNew, null,
            Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StackRow(icon: ImageVector, title: String, lead: String, tech: List<String>) {
    SettingRow(icon, title, lead)
    FlowRow(
        Modifier.padding(start = 74.dp, end = 20.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        tech.forEach {
            Text(
                it,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}
