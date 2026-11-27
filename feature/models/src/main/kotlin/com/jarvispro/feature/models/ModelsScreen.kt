package com.jarvispro.feature.models

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jarvispro.core.common.model.ProviderId
import com.jarvispro.core.designsystem.JarvisCard
import com.jarvispro.core.designsystem.JarvisColors
import com.jarvispro.core.designsystem.JarvisDimens
import com.jarvispro.core.designsystem.JarvisTheme
import com.jarvispro.core.designsystem.SectionHeader
import com.jarvispro.core.designsystem.StatusChip
import org.koin.androidx.compose.koinViewModel

@Composable
fun ModelsRoot(
    viewModel: ModelsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.editor != null) {
        viewModel.onAction(ModelsAction.OnEditorDismiss)
    }
    ModelsScreen(state = state, onAction = viewModel::onAction)
}

@Composable
fun ModelsScreen(
    state: ModelsState,
    onAction: (ModelsAction) -> Unit,
) {
    val editor = state.editor
    if (editor != null) {
        ProviderEditor(editor = editor, onAction = onAction)
    } else {
        ModelsList(state = state, onAction = onAction)
    }
}

@Composable
private fun ModelsList(state: ModelsState, onAction: (ModelsAction) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = JarvisDimens.ScreenPadding, vertical = 16.dp),
    ) {
        item {
            Text(
                text = "Models",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Connect an AI provider. Keys stay on this device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item { SectionHeader(title = "Providers") }
        items(items = state.providers, key = { it.providerId.name }) { card ->
            ProviderCard(card = card, onAddKey = { onAction(ModelsAction.OnAddKeyClick(card.providerId)) })
            Spacer(modifier = Modifier.height(10.dp))
        }

        item { SectionHeader(title = "Configured models") }
        if (state.accounts.isEmpty()) {
            item {
                JarvisCard {
                    Text(
                        text = "No models configured yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add an API key to a provider above to configure a model.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(items = state.accounts, key = { it.id }) { account ->
                AccountCard(
                    account = account,
                    onSetPrimary = { onAction(ModelsAction.OnSetPrimary(account.id)) },
                    onSetBackup = { onAction(ModelsAction.OnSetBackup(account.id)) },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        item { SectionHeader(title = "Primary and backup") }
        item {
            JarvisCard {
                Text(
                    text = "Primary: ${state.primaryLabel}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Backup: ${state.backupLabel}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun ProviderCard(card: ProviderCardUi, onAddKey: () -> Unit) {
    JarvisCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = card.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusChip(
                label = if (card.configuredCount == 0) "Not configured" else "${card.configuredCount} configured",
                color = if (card.configuredCount == 0) JarvisColors.Offline else MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onAddKey,
            modifier = Modifier.heightIn(min = JarvisDimens.TouchTarget),
        ) {
            Text(if (card.configuredCount == 0) "Add API key" else "Add another account")
        }
    }
}

@Composable
private fun AccountCard(
    account: AccountUi,
    onSetPrimary: () -> Unit,
    onSetBackup: () -> Unit,
) {
    JarvisCard {
        Text(
            text = account.label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "${account.providerName} · ${account.modelLabel}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        StatusChip(label = account.statusLabel, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(
                onClick = onSetPrimary,
                enabled = !account.isPrimary,
                modifier = Modifier.heightIn(min = JarvisDimens.TouchTarget),
            ) {
                Text(if (account.isPrimary) "Primary" else "Set primary")
            }
            TextButton(
                onClick = onSetBackup,
                enabled = !account.isBackup,
                modifier = Modifier.heightIn(min = JarvisDimens.TouchTarget),
            ) {
                Text(if (account.isBackup) "Backup" else "Set backup")
            }
        }
    }
}

@Composable
private fun ProviderEditor(editor: ProviderEditorState, onAction: (ModelsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = JarvisDimens.ScreenPadding, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onAction(ModelsAction.OnEditorDismiss) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to models")
            }
            Text(
                text = "Add ${editor.displayName}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = editor.displayName,
            onValueChange = { onAction(ModelsAction.OnEditorNameChange(it)) },
            label = { Text("Account name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = editor.apiKey,
            onValueChange = { onAction(ModelsAction.OnEditorApiKeyChange(it)) },
            label = { Text("API key") },
            singleLine = true,
            visualTransformation = if (editor.showKey) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { onAction(ModelsAction.OnToggleKeyVisibility) }) {
                    Icon(
                        imageVector = if (editor.showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (editor.showKey) "Hide API key" else "Show API key",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (editor.providerId.requiresBaseUrl) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = editor.baseUrl,
                onValueChange = { onAction(ModelsAction.OnEditorBaseUrlChange(it)) },
                label = { Text("Base URL (OpenAI-compatible)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        JarvisCard {
            Text(
                text = "Connection",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Not tested",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = {},
            enabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = JarvisDimens.TouchTarget),
        ) {
            Text("Test connection")
        }
        Text(
            text = "Connection testing arrives in Milestone 4.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = JarvisDimens.TouchTarget),
        ) {
            Text("Save key")
        }
        Text(
            text = "Secure storage arrives in Milestone 4. Until then the key stays in memory only and is never written to logs.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070B14)
@Composable
private fun ModelsScreenPreview() {
    JarvisTheme {
        ModelsScreen(
            state = ModelsState(
                providers = ProviderId.entries.map {
                    ProviderCardUi(it, it.displayName, it.description, configuredCount = 0)
                },
            ),
            onAction = {},
        )
    }
}
