package com.falalingua.app.ui.dialogue

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.domain.model.ChatMessage
import com.falalingua.app.domain.model.DialogueScenario

@Composable
fun DialogueRoute(
    viewModel: DialogueViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) viewModel.toggleRecording()
    }

    DialogueScreen(
        state = state,
        onSelectScenario = { viewModel.startScenario(it, autoSpeak = true) },
        onReplayAudio = { text -> viewModel.replayNpcLine(text, slow = false) },
        onToggleHint = viewModel::toggleHint,
        onTypedReplyChange = viewModel::updateTypedReply,
        onSubmitTypedReply = viewModel::submitTypedReply,
        onToggleMic = {
            if (hasAudioPermission) {
                viewModel.toggleRecording()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        onRestartScenario = {
            state.selectedScenario?.let { viewModel.startScenario(it, autoSpeak = true) }
        }
    )
}

@Composable
fun DialogueScreen(
    state: DialogueUiState,
    onSelectScenario: (DialogueScenario) -> Unit,
    onReplayAudio: (String) -> Unit,
    onToggleHint: () -> Unit,
    onTypedReplyChange: (String) -> Unit,
    onSubmitTypedReply: () -> Unit,
    onToggleMic: () -> Unit,
    onRestartScenario: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.availableScenarios, key = { it.id }) { scenario ->
                FilterChip(
                    selected = scenario.id == state.selectedScenario?.id,
                    onClick = { onSelectScenario(scenario) },
                    label = { Text("${scenario.level.code} • ${scenario.title}") }
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                DialogueBubble(
                    message = msg,
                    onReplay = { onReplayAudio(msg.targetText) }
                )
            }
        }

        Surface(
            tonalElevation = 3.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.isScenarioCompleted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Ολοκληρώθηκε",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Συγχαρητήρια! Ολοκλήρωσες τον διάλογο.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onRestartScenario,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Επανάληψη")
                        Spacer(Modifier.width(8.dp))
                        Text("Επανάληψη Διαλόγου")
                    }
                } else {
                    state.activeTurn?.let { turn ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Αποστολή: ${turn.userPromptGreek}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onToggleHint) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = "Βοήθεια", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (state.showHint) "Απόκρυψη" else "Βοήθεια")
                            }
                        }

                        if (state.showHint) {
                            Text(
                                text = "Πες: «${turn.expectedUserTarget}»",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "[ ${turn.userPhoneticGuide} ]",
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    state.errorMessage?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.typedReply,
                            onValueChange = onTypedReplyChange,
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Γραπτή απάντηση…") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        FilledTonalButton(
                            onClick = onSubmitTypedReply,
                            enabled = state.typedReply.isNotBlank(),
                            modifier = Modifier.defaultMinSize(minHeight = 52.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Αποστολή")
                        }
                    }

                    Button(
                        onClick = onToggleMic,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = "Απάντηση με φωνή"
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                state.isListening && state.livePartialText.isNotBlank() ->
                                    "«${state.livePartialText}»"
                                state.isListening -> "Σε ακούω… Πάτησε για τέλος"
                                else -> "Απάντησε με Φωνή (${state.activeLanguage.bcp47Tag})"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogueBubble(
    message: ChatMessage,
    onReplay: () -> Unit
) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val containerColor = if (message.isUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.targetText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalIconButton(
                        onClick = onReplay,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Ακρόαση μηνύματος"
                        )
                    }
                }

                Text(
                    text = message.translationOrFeedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                message.score?.let { score ->
                    Text(
                        text = "Ακρίβεια προφοράς: $score%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
