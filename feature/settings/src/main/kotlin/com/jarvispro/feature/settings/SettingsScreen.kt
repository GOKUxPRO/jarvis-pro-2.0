package com.jarvispro.feature.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jarvispro.core.common.model.Personality
import com.jarvispro.core.common.model.RoutingMode
import com.jarvispro.core.designsystem.JarvisDimens
import com.jarvispro.core.designsystem.JarvisTheme
import com.jarvispro.core.designsystem.ObserveAsEvents
import com.jarvispro.core.designsystem.SectionHeader
import com.jarvispro.core.designsystem.SettingRow
import com.jarvispro.core.designsystem.StatusChip
import com.jarvispro.core.designsystem.JarvisColors
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsRoot(
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            SettingsUiEvent.OpenAppSettings -> {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                )
                context.startActivity(intent)
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAction(SettingsAction.OnResume)
    }

    SettingsScreen(state = state, onAction = viewModel::onAction)
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = JarvisDimens.ScreenPadding, vertical = 16.dp),
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item { SectionHeader(title = "General") }
        item {
            SettingRow(
                title = "Assistant nickname",
                supportingText = state.nickname,
                onClick = { onAction(SettingsAction.OnNicknameClick) },
            )
        }
        item {
            SettingRow(
                title = "Personality",
                supportingText = "${state.personality.label}: ${state.personality.summary}",
                onClick = { onAction(SettingsAction.OnPersonalityClick) },
            )
        }
        item {
            SettingRow(
                title = "Theme",
                supportingText = "Dark. A light theme is planned.",
                enabled = false,
            )
        }

        item { SectionHeader(title = "AI and models") }
        item {
            RoutingModeRow(
                selected = state.routingMode,
                onSelect = { onAction(SettingsAction.OnRoutingModeSelected(it)) },
            )
        }
        item {
            SettingRow(
                title = "Providers and models",
                supportingText = "Manage API keys and models in the Models tab.",
                enabled = false,
            )
        }

        item { SectionHeader(title = "Voice") }
        item {
            SettingRow(
                title = "Voice engine and language",
                supportingText = "Available in Milestone 7.",
                enabled = false,
            )
        }

        item { SectionHeader(title = "Wake word") }
        item {
            SettingRow(
                title = "Hey Jarvis listening",
                supportingText = "Available in Milestone 8.",
                enabled = false,
            )
        }

        item { SectionHeader(title = "Permissions") }
        item {
            SettingRow(
                title = "Microphone",
                supportingText = if (state.microphoneGranted) {
                    "Allowed"
                } else {
                    "Not allowed. Voice commands need it. Requested in Milestone 3."
                },
                trailing = { GrantChip(granted = state.microphoneGranted) },
            )
        }
        item {
            SettingRow(
                title = "Notifications",
                supportingText = if (state.notificationsGranted) "Allowed" else "Not allowed",
                trailing = { GrantChip(granted = state.notificationsGranted) },
            )
        }
        item {
            SettingRow(
                title = "Open app settings",
                supportingText = "Change permissions in Android settings.",
                onClick = { onAction(SettingsAction.OnOpenAppSettingsClick) },
            )
        }

        item { SectionHeader(title = "Memory") }
        item {
            SettingRow(
                title = "Memory",
                supportingText = "Available in Milestone 6.",
                enabled = false,
            )
        }

        item { SectionHeader(title = "Automation") }
        item {
            SettingRow(
                title = "Phone control",
                supportingText = "Available in Milestone 9.",
                enabled = false,
            )
        }
        item {
            SettingRow(
                title = "Routines",
                supportingText = "Available in Milestone 10.",
                enabled = false,
            )
        }

        item { SectionHeader(title = "Privacy") }
        item {
            SettingRow(
                title = "API keys",
                supportingText = "Keys are not stored yet. Encrypted storage arrives in Milestone 4.",
                enabled = false,
            )
        }
        item {
            SettingRow(
                title = "Where messages go",
                supportingText = "Once AI is connected, messages go only to the provider you choose.",
                enabled = false,
            )
        }

        item { SectionHeader(title = "Advanced") }
        item {
            SettingRow(
                title = "Connection",
                supportingText = if (state.isOnline) "Online" else "Offline",
            )
        }
        item {
            SettingRow(
                title = "Device",
                supportingText = state.androidVersion,
            )
        }
    }

    when (state.dialog) {
        SettingsDialog.NICKNAME -> AlertDialog(
            onDismissRequest = { onAction(SettingsAction.OnDialogDismiss) },
            title = { Text("Assistant nickname") },
            text = {
                OutlinedTextField(
                    value = state.nicknameDraft,
                    onValueChange = { onAction(SettingsAction.OnNicknameDraftChange(it)) },
                    label = { Text("Nickname") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { onAction(SettingsAction.OnNicknameSave) },
                    enabled = state.nicknameDraft.isNotBlank(),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(SettingsAction.OnDialogDismiss) }) {
                    Text("Cancel")
                }
            },
        )

        SettingsDialog.PERSONALITY -> AlertDialog(
            onDismissRequest = { onAction(SettingsAction.OnDialogDismiss) },
            title = { Text("Personality") },
            text = {
                Column {
                    Personality.entries.forEach { personality ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = JarvisDimens.TouchTarget)
                                .selectable(
                                    selected = personality == state.personality,
                                    onClick = { onAction(SettingsAction.OnPersonalitySelected(personality)) },
                                    role = Role.RadioButton,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = personality == state.personality,
                                onClick = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = personality.label, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = personality.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onAction(SettingsAction.OnDialogDismiss) }) {
                    Text("Close")
                }
            },
        )

        null -> Unit
    }
}

@Composable
private fun GrantChip(granted: Boolean) {
    StatusChip(
        label = if (granted) "Allowed" else "Off",
        color = if (granted) MaterialTheme.colorScheme.primary else JarvisColors.Offline,
    )
}

@Composable
private fun RoutingModeRow(
    selected: RoutingMode,
    onSelect: (RoutingMode) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = "Routing",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Auto picks a configured model and falls back to your backup. Takes effect once providers are connected.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RoutingMode.entries.forEach { mode ->
                FilterChip(
                    selected = mode == selected,
                    onClick = { onSelect(mode) },
                    label = { Text(mode.label) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = JarvisDimens.TouchTarget),
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, backgroundColor = 0xFF070B14)
@Composable
private fun SettingsScreenPreview() {
    JarvisTheme {
        SettingsScreen(
            state = SettingsState(androidVersion = "Android 14"),
            onAction = {},
        )
    }
}
