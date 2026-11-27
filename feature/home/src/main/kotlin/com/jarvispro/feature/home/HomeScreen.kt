package com.jarvispro.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jarvispro.core.designsystem.JarvisColors
import com.jarvispro.core.designsystem.JarvisDimens
import com.jarvispro.core.designsystem.JarvisTheme
import com.jarvispro.core.designsystem.ObserveAsEvents
import com.jarvispro.core.designsystem.SectionHeader
import com.jarvispro.core.designsystem.SettingRow
import com.jarvispro.core.designsystem.StatusChip
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoot(
    onNavigateToChat: (conversationId: String?, initialMessage: String?) -> Unit,
    onNavigateToModels: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is HomeEvent.NavigateToChat -> onNavigateToChat(event.conversationId, event.initialMessage)
            HomeEvent.NavigateToModels -> onNavigateToModels()
            HomeEvent.NavigateToSettings -> onNavigateToSettings()
            is HomeEvent.ShowMessage -> scope.launch { snackbarHostState.showSnackbar(event.text) }
        }
    }

    HomeScreen(
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = JarvisDimens.ScreenPadding)
                .padding(top = 16.dp, bottom = 8.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                HomeHeader(state = state, onAction = onAction)
                Spacer(modifier = Modifier.height(20.dp))
                Greeting(nickname = state.nickname)
                Spacer(modifier = Modifier.height(20.dp))
                OrbSection(state = state.orbState)
                QuickActions(onAction = onAction)
                SectionHeader(title = "Recent conversations")
                RecentConversations(
                    conversations = state.recentConversations,
                    onAction = onAction,
                )
            }
            InputBar(
                text = state.inputText,
                isGenerating = state.isGenerating,
                onTextChange = { onAction(HomeAction.OnInputChange(it)) },
                onSend = { onAction(HomeAction.OnSendClick) },
                onStop = { onAction(HomeAction.OnStopClick) },
                onMic = { onAction(HomeAction.OnMicClick) },
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
        )
    }
}

@Composable
private fun HomeHeader(state: HomeState, onAction: (HomeAction) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "JARVIS",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusChip(
                    label = if (state.isOnline) "Online" else "Offline",
                    color = if (state.isOnline) MaterialTheme.colorScheme.primary else JarvisColors.Offline,
                )
                Spacer(modifier = Modifier.width(8.dp))
                ModelChip(
                    label = state.modelLabel,
                    onClick = { onAction(HomeAction.OnModelChipClick) },
                )
            }
        }
        IconButton(onClick = { onAction(HomeAction.OnSettingsClick) }) {
            Icon(Icons.Filled.Settings, contentDescription = "Open settings")
        }
    }
}

@Composable
private fun ModelChip(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = JarvisDimens.TouchTarget)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Greeting(nickname: String) {
    Text(
        text = "Hello, $nickname!",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Text(
        text = "કેમ છો, $nickname? Kya haal hai?",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "I'm always here. What's on your mind?",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun OrbSection(state: OrbState) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AiOrb(
            state = state,
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .aspectRatio(1f),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = state.statusLabel(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun QuickActions(onAction: (HomeAction) -> Unit) {
    SectionHeader(title = "Quick actions")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QuickAction.entries.forEach { action ->
            AssistChip(
                onClick = { onAction(HomeAction.OnQuickActionClick(action)) },
                label = { Text(action.label) },
                leadingIcon = {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
                modifier = Modifier.heightIn(min = JarvisDimens.TouchTarget),
            )
        }
    }
}

@Composable
private fun RecentConversations(
    conversations: List<ConversationSummaryUi>,
    onAction: (HomeAction) -> Unit,
) {
    if (conversations.isEmpty()) {
        Text(
            text = "No conversations yet. Say hello below.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    conversations.forEach { conversation ->
        SettingRow(
            title = conversation.title,
            supportingText = "${conversation.messageCount} messages",
            onClick = { onAction(HomeAction.OnRecentConversationClick(conversation.id)) },
        )
    }
}

@Composable
private fun InputBar(
    text: String,
    isGenerating: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onMic: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Ask Jarvis anything") },
            maxLines = 4,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
        )
        IconButton(onClick = onMic) {
            Icon(Icons.Filled.Mic, contentDescription = "Voice input")
        }
        if (isGenerating) {
            IconButton(onClick = onStop) {
                Icon(Icons.Filled.Stop, contentDescription = "Stop generating")
            }
        } else {
            IconButton(onClick = onSend, enabled = text.isNotBlank()) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070B14)
@Composable
private fun HomeScreenPreview() {
    JarvisTheme {
        HomeScreen(
            state = HomeState(
                nickname = "Buddy",
                modelLabel = "Llama 3 · Groq",
                recentConversations = listOf(
                    ConversationSummaryUi(id = "1", title = "Plan my week", messageCount = 4),
                ),
            ),
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
