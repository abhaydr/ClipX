package app.abhaydr.clipx

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = ClipXPreferences(this)
        setContent {
            ClipXTheme {
                var hapticEnabled by remember { mutableStateOf(prefs.hapticFeedbackEnabled) }
                var selectedDelay by remember { mutableStateOf(prefs.autoCleanDelay) }

                SettingsScreen(
                    hapticEnabled = hapticEnabled,
                    onHapticChanged = { enabled ->
                        hapticEnabled = enabled
                        prefs.hapticFeedbackEnabled = enabled
                    },
                    selectedDelay = selectedDelay,
                    onDelaySelected = { delay ->
                        selectedDelay = delay
                        prefs.autoCleanDelay = delay
                    },
                    onCleanNow = {
                        Utils(this).clean(showToast = true)
                    },
                    onOpenNotificationSettings = {
                        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    onRequestAddTile = {
                        requestAddQuickSettingsTile(this)
                    },
                )
            }
        }
    }

    private fun requestAddQuickSettingsTile(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = context.getSystemService(StatusBarManager::class.java)
            statusBarManager?.requestAddTileService(
                ComponentName(context, CleanClipboardTileService::class.java),
                context.getString(R.string.tile_label),
                Icon.createWithResource(context, R.drawable.ic_tile_clean),
                ContextCompat.getMainExecutor(context),
            ) {}
        }
    }
}

@Composable
private fun ClipXTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SettingsScreen(
    hapticEnabled: Boolean,
    onHapticChanged: (Boolean) -> Unit,
    selectedDelay: AutoCleanDelay,
    onDelaySelected: (AutoCleanDelay) -> Unit,
    onCleanNow: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onRequestAddTile: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(text = stringResource(R.string.settings_title)) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            ActionsSection(
                onCleanNow = onCleanNow,
                onRequestAddTile = onRequestAddTile,
            )

            HorizontalDivider()

            AutoCleanSection(
                selectedDelay = selectedDelay,
                onDelaySelected = onDelaySelected,
                onOpenNotificationSettings = onOpenNotificationSettings,
            )

            HorizontalDivider()

            FeedbackSection(
                hapticEnabled = hapticEnabled,
                onHapticChanged = onHapticChanged,
            )

            HorizontalDivider()

            PrivacySection()

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ActionsSection(
    onCleanNow: () -> Unit,
    onRequestAddTile: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = stringResource(R.string.quick_actions),
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            supportingContent = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(onClick = onCleanNow) {
                        Text(text = stringResource(R.string.clean_now))
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        FilledTonalButton(onClick = onRequestAddTile) {
                            Text(text = stringResource(R.string.add_qs_tile))
                        }
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AutoCleanSection(
    selectedDelay: AutoCleanDelay,
    onDelaySelected: (AutoCleanDelay) -> Unit,
    onOpenNotificationSettings: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = {
                Text(
                    text = stringResource(R.string.auto_clean_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            supportingContent = {
                Text(text = stringResource(R.string.auto_clean_summary))
            },
            trailingContent = {
                FilledTonalButton(onClick = onOpenNotificationSettings) {
                    Text(text = stringResource(R.string.grant_access))
                }
            },
        )
        ListItem(
            headlineContent = {
                Text(
                    text = stringResource(R.string.auto_clean_delay_title),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            supportingContent = {
                FlowRow(
                    horizontalArrangement = Arrangement.Start,
                ) {
                    AutoCleanDelay.entries.forEach { delay ->
                        FilterChip(
                            selected = selectedDelay == delay,
                            onClick = { onDelaySelected(delay) },
                            label = { Text(text = stringResource(delay.labelRes)) },
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun FeedbackSection(
    hapticEnabled: Boolean,
    onHapticChanged: (Boolean) -> Unit,
) {
    ListItem(
        headlineContent = {
            Text(
                text = stringResource(R.string.haptic_feedback_title),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = {
            Text(text = stringResource(R.string.haptic_feedback_summary))
        },
        trailingContent = {
            Switch(
                checked = hapticEnabled,
                onCheckedChange = onHapticChanged,
            )
        },
    )
}

@Composable
private fun PrivacySection() {
    ListItem(
        headlineContent = {
            Text(
                text = stringResource(R.string.privacy_title),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = {
            Text(text = stringResource(R.string.privacy_summary))
        },
    )
}
