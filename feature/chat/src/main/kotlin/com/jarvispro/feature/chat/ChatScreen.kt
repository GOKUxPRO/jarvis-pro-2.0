package com.jarvispro.feature.chat

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jarvispro.core.designsystem.EmptyState
import com.jarvispro.core.designsystem.ErrorCard
import com.jarvispro.core.designsystem.JarvisDimens
import com.jarvispro.core.designsystem.JarvisTheme
import com.jarvispro.core.designsystem.LoadingState
import com.jarvispro.core.designsystem.ObserveAsEvents
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ChatRoot(
    conversationId: String?,
    initialMessage: String?,
    onNavigateToModels: () -> Unit,
    viewModel: ChatViewModel = koinViewModel(
        parameters = { parametersOf(ChatArgs(conversationId, initialMessage)) },
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ChatUiEvent.CopyText -> {
                context.getSystemService(ClipboardManager::class.java)
                    ?.setPrimaryClip(ClipData.newPlainText("Jarvis reply", event.text))
                scope.launch { snackbarHostState.showSnackbar("Copied") }
            }
            ChatUiEvent.NavigateToModels -> onNavigateToModels()
        }
    }

    ChatScreen(
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun ChatScreen(
    state: ChatState,
    onAction: (ChatAction) -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    Scaffold(
        topBar = { ChatTopBar(state = state, onAction = onAction) },
        bottomBar = {
            ChatInputBar(
                draft = state.draft,
                isGenerating = state.isGenerating,
                onDraftChange = { onAction(ChatAction.OnDraftChange(it)) },
                onSend = { onAction(ChatAction.OnSendClick) },
                onStop = { onAction(ChatAction.OnStopClick) },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                state.isLoading -> LoadingState()
                state.messages.isEmpty() && state.streamingText == null && state.error == null ->
                    EmptyState(
                        title = "Start a conversation",
                        message = "Ask anything. Jarvis replies using the AI provider you connect in Models.",
                    )
                else -> MessageList(state = state, onAction = onAction)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopBar(state: ChatState, onAction: (ChatAction) -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = if (state.conversationId == null) "New conversation" else "Chat",
                style = MaterialTheme.typography.titleMedium,
            )
        },
        actions = {
            ModelSelector(
                label = state.modelLabel,
                options = state.modelOptions,
                selectedAccountId = state.selectedAccountId,
                onSelect = { onAction(ChatAction.OnModelSelected(it)) },
                onOpenModels = { onAction(ChatAction.OnOpenModelsClick) },
            )
            IconButton(onClick = { onAction(ChatAction.OnNewConversationClick) }) {
                Icon(Icons.Filled.Add, contentDescription = "New conversation")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun ModelSelector(
    label: String,
    options: List<ModelOptionUi>,
    selectedAccountId: String?,
    onSelect: (String) -> Unit,
    onOpenModels: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier.heightIn(min = JarvisDimens.TouchTarget),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose model")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (options.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Add a provider in Models") },
                    onClick = {
                        expanded = false
                        onOpenModels()
                    },
                )
            } else {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        onClick = {
                            expanded = false
                            onSelect(option.accountId)
                        },
                        trailingIcon = {
                            if (option.accountId == selectedAccountId) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected")
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageList(state: ChatState, onAction: (ChatAction) -> Unit) {
    val listState = rememberLazyListState()
    val itemCount = state.messages.size +
        (if (state.streamingText != null) 1 else 0) +
        (if (state.error != null) 1 else 0)

    LaunchedEffect(itemCount) {
        if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = state.messages, key = { it.id }) { message ->
            MessageBubble(
                message = message,
                onCopy = { onAction(ChatAction.OnCopyMessage(message.id)) },
            )
        }
        state.streamingText?.let { text ->
            item(key = "streaming") {
                Bubble(text = text.ifEmpty { "..." }, isUser = false)
            }
        }
        state.error?.let { error ->
            item(key = "error") {
                val action = error.primaryAction(onAction)
                ErrorCard(
                    title = error.title,
                    message = error.message,
                    actionLabel = action?.first,
                    onAction = action?.second,
                )
            }
        }
    }
}

private fun ChatErrorUi.primaryAction(onAction: (ChatAction) -> Unit): Pair<String, () -> Unit>? = when {
    showOpenModels -> "Open Models" to { onAction(ChatAction.OnOpenModelsClick) }
    showRetry -> "Retry" to { onAction(ChatAction.OnRetryClick) }
    else -> null
}

@Composable
private fun MessageBubble(message: ChatMessageUi, onCopy: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
    ) {
        Bubble(text = message.text, isUser = message.isUser)
        if (!message.isUser) {
            IconButton(onClick = onCopy) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy reply")
            }
        }
    }
}

@Composable
private fun Bubble(text: String, isUser: Boolean) {
    Surface(
        shape = RoundedCornerShape(JarvisDimens.BubbleRadius),
        color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.widthIn(max = 320.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ChatInputBar(
    draft: String,
    isGenerating: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Message Jarvis") },
            maxLines = 5,
            shape = RoundedCornerShape(24.dp),
        )
        if (isGenerating) {
            IconButton(onClick = onStop) {
                Icon(Icons.Filled.Stop, contentDescription = "Stop generating")
            }
        } else {
            IconButton(onClick = onSend, enabled = draft.isNotBlank()) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, backgroundColor = 0xFF070B14)
@Composable
private fun ChatScreenPreview() {
    JarvisTheme {
        ChatScreen(
            state = ChatState(
                conversationId = "preview",
                messages = listOf(
                    ChatMessageUi(id = "1", text = "Kem cho Jarvis?", isUser = true),
                    ChatMessageUi(id = "2", text = "Hu majama chhu! Kaho, shu madad joie?", isUser = false),
                ),
                modelLabel = "Llama 3 · Groq",
            ),
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
