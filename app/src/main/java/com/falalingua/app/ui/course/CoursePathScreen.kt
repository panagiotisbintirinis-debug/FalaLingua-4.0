package com.falalingua.app.ui.course

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.ui.components.PronunciationFeedbackCard
import com.falalingua.app.ui.theme.BrandCoral
import com.falalingua.app.ui.theme.BrandNavy
import com.falalingua.app.ui.theme.BrandTeal

@Composable
fun CoursePathRoute(
    viewModel: CoursePathViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) viewModel.toggleMic()
    }

    val onRequestOrToggleMic = {
        if (hasAudioPermission) {
            viewModel.toggleMic()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    if (state.activeUnit == null) {
        CourseMapScreen(
            state = state,
            onOpenUnit = viewModel::openUnit,
            onUnlockAll = viewModel::unlockAllUnitsForPreview
        )
    } else {
        UnitLessonScreen(
            state = state,
            onCloseUnit = viewModel::closeUnit,
            onSelectStage = viewModel::selectStage,
            onSpeak = viewModel::speakText,
            onToggleReveal = viewModel::toggleRevealText,
            onToggleMic = onRequestOrToggleMic,
            onNextDrill = viewModel::nextDrillPhrase,
            onToggleSpellingMode = viewModel::toggleSpellingInputMode,
            onTapTile = viewModel::tapTile,
            onRemoveTile = viewModel::removeTile,
            onUpdateTypedSpelling = viewModel::updateTypedSpelling,
            onAppendAccent = viewModel::appendAccent,
            onClearSpelling = viewModel::clearSpelling,
            onCheckSpelling = viewModel::checkSpelling,
            onNextSpelling = viewModel::nextSpellingWord,
            onToggleDialogueHint = viewModel::toggleDialogueHint,
            onTypedDialogueChange = viewModel::updateTypedDialogueReply,
            onSubmitTypedDialogue = viewModel::submitTypedDialogueReply
        )
    }
}

@Composable
private fun CourseMapScreen(
    state: CoursePathUiState,
    onOpenUnit: (com.falalingua.app.domain.model.CurriculumUnit) -> Unit,
    onUnlockAll: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Μονοπάτι Erasmus • ${state.activeLanguage.greekDisplayName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Μέθοδος: Αυτί Πρώτα (0.72x / 1.0x) → Υποχρεωτική Προφορά στο Μικρόφωνο → Φωνητική Ακτινογραφία & Συνειρμοί → Διάλογος.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ξεκλειδωμένες: ${state.maxUnlockedUnit} / ${state.units.size} Ενότητες",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavy
                        )
                        if (state.maxUnlockedUnit < state.units.size) {
                            TextButton(onClick = onUnlockAll) {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ξεκλείδωμα όλων")
                            }
                        }
                    }
                }
            }
        }

        items(state.units, key = { "${it.language.code}_${it.unitNumber}" }) { unit ->
            val unlocked = unit.unitNumber <= state.maxUnlockedUnit
            val unitPhrases = state.allPhrases.filter { it.unit == unit.unitNumber }
            val mastered = unitPhrases.count { it.bestScore >= 75 }
            val progress = if (unitPhrases.isNotEmpty()) mastered.toFloat() / unitPhrases.size.toFloat() else 0f

            Card(
                onClick = { if (unlocked) onOpenUnit(unit) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (unlocked) {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 2.dp else 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = {},
                            label = { Text("${unit.level.code} • Ενότητα ${unit.unitNumber}") }
                        )
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Κλειδωμένη ενότητα",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (progress >= 0.8f) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Ολοκληρωμένη",
                                tint = Color(0xFF1B7A1B)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Έναρξη",
                                tint = BrandTeal
                            )
                        }
                    }

                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = unit.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "🎯 ${unit.phoneticFocusTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandTeal,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (unlocked && unitPhrases.isNotEmpty()) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = BrandTeal,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        Text(
                            text = "Κατακτημένες προτάσεις: $mastered / ${unitPhrases.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnitLessonScreen(
    state: CoursePathUiState,
    onCloseUnit: () -> Unit,
    onSelectStage: (UnitLessonStage) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onToggleReveal: () -> Unit,
    onToggleMic: () -> Unit,
    onNextDrill: () -> Unit,
    onToggleSpellingMode: () -> Unit,
    onTapTile: (UnitLetterTile) -> Unit,
    onRemoveTile: (UnitLetterTile) -> Unit,
    onUpdateTypedSpelling: (String) -> Unit,
    onAppendAccent: (String) -> Unit,
    onClearSpelling: () -> Unit,
    onCheckSpelling: () -> Unit,
    onNextSpelling: () -> Unit,
    onToggleDialogueHint: () -> Unit,
    onTypedDialogueChange: (String) -> Unit,
    onSubmitTypedDialogue: () -> Unit
) {
    val unit = state.activeUnit ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalIconButton(onClick = onCloseUnit) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Πίσω στις ενότητες")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = unit.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${state.unitWords.size} λέξεις • ${state.unitPhrases.size} προτάσεις",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandTeal
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(UnitLessonStage.entries) { st ->
                FilterChip(
                    selected = state.stage == st,
                    onClick = { onSelectStage(st) },
                    label = { Text(st.title) }
                )
            }
        }

        when (state.stage) {
            UnitLessonStage.RULE_AND_BRIDGE -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Φωνητικός Κανόνας Ενότητας",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandTeal,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = unit.phoneticFocusTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = unit.phoneticFocusExplanation,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = "🧠 ${unit.bridgeRuleTip}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Λέξεις-Κλειδιά Ενότητας (Άκουσε αργά & κανονικά):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                state.unitWords.take(10).forEach { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${entry.displayWithArticle}  —  ${entry.greekTranslation}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "[ ${entry.phoneticGuide} ] • Ακτινογραφία: ${entry.phoneticXray}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontStyle = FontStyle.Italic,
                                    color = BrandTeal
                                )
                                if (entry.cognitiveBridge.isNotBlank()) {
                                    Text(
                                        text = entry.cognitiveBridge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilledTonalIconButton(onClick = { onSpeak(entry.word, false) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Ακρόαση")
                                }
                                FilledTonalIconButton(onClick = { onSpeak(entry.word, true) }) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Αργά")
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { onSelectStage(UnitLessonStage.EAR_AND_SPEAK) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                ) {
                    Text("Έναρξη: Αυτί Πρώτα & Προφορά")
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }

            UnitLessonStage.EAR_AND_SPEAK -> {
                val phrase = state.currentDrillPhrase
                if (phrase != null) {
                    Text(
                        text = "Πρόταση ${state.currentDrillIndex + 1} από ${state.unitPhrases.size} • Βήμα 1: Άκουσε, Βήμα 2: Πες το!",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandTeal,
                        fontWeight = FontWeight.Bold
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Hearing, contentDescription = null, tint = BrandCoral)
                                Text(
                                    text = "Σημασία στα Ελληνικά:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = phrase.greekTranslation,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onSpeak(phrase.targetText, false) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Άκουσε (1.0x)")
                                }
                                FilledTonalButton(
                                    onClick = { onSpeak(phrase.targetText, true) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Αργά (0.72x)")
                                }
                            }

                            if (state.isTextRevealed) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = phrase.targetText,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "[ ${phrase.phoneticGuide} ]",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = BrandTeal
                                        )
                                        if (phrase.phoneticXray.isNotBlank()) {
                                            Text(
                                                text = "Ακτινογραφία (σε [] όσα καταπίνονται): ${phrase.phoneticXray}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        if (phrase.cognitiveBridge.isNotBlank()) {
                                            Text(
                                                text = "Συνειρμός: ${phrase.cognitiveBridge}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onToggleReveal,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Κρυφό κείμενο (Αυτί Πρώτα) — Πάτησε για αποκάλυψη")
                                }
                            }
                        }
                    }

                    // Mandatory Speaking Mic
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val pulse by animateFloatAsState(
                            targetValue = if (state.isListeningMic) 1.08f else 1f,
                            label = "unitMicPulse"
                        )
                        Surface(
                            onClick = onToggleMic,
                            shape = CircleShape,
                            color = if (state.isListeningMic) BrandCoral else BrandTeal,
                            modifier = Modifier
                                .size(76.dp)
                                .scale(pulse)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isListeningMic) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = "Πες τη φράση",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Text(
                            text = when {
                                state.isListeningMic && state.livePartialSpeech.isNotBlank() ->
                                    "«${state.livePartialSpeech}»"
                                state.isListeningMic -> "Σε ακούω… Επανάλαβε στα ${state.activeLanguage.shortLabel}"
                                state.hasSpokenCurrentItem -> "Επιβεβαιώθηκε η προφορά σου! Πάτησε «Επόμενη»."
                                else -> "Υποχρεωτικό βήμα: Πάτησε το μικρόφωνο και πες τη φράση"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        state.speechError?.let { err ->
                            Text(text = err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    state.pronunciationResult?.let { res ->
                        PronunciationFeedbackCard(result = res, languageTag = state.activeLanguage.bcp47Tag)
                    }

                    state.semanticVerificationNote?.let { note ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "🤖 $note",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = onNextDrill,
                        enabled = state.hasSpokenCurrentItem,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                    ) {
                        Text(if (state.hasSpokenCurrentItem) "Επόμενη Πρόταση" else "Πες πρώτα τη φράση στο μικρόφωνο")
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }

            UnitLessonStage.SPELLING -> {
                val entry = state.currentSpellingWord
                if (entry != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ορθογραφία Ενότητας (${state.spellingIndex + 1}/${state.unitWords.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onToggleSpellingMode) {
                            Text(if (state.useKeyboardSpelling) "Πλακίδια" else "Πληκτρολόγιο")
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = entry.greekTranslation, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onSpeak(entry.word, false) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Άκουσε")
                                }
                                FilledTonalButton(onClick = { onSpeak(entry.word, true) }) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Αργά")
                                }
                            }
                        }
                    }

                    if (!state.useKeyboardSpelling) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 60.dp)
                        ) {
                            FlowRow(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                state.selectedTiles.forEach { tile ->
                                    AssistChip(
                                        onClick = { onRemoveTile(tile) },
                                        label = { Text(tile.char.toString(), fontWeight = FontWeight.Bold) }
                                    )
                                }
                            }
                        }

                        val usedIds = state.selectedTiles.map { it.id }.toSet()
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.scrambledTiles.filterNot { it.id in usedIds }.forEach { tile ->
                                SuggestionChip(
                                    onClick = { onTapTile(tile) },
                                    label = { Text(tile.char.toString(), fontWeight = FontWeight.SemiBold) }
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = state.typedSpelling,
                            onValueChange = onUpdateTypedSpelling,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Γράψε τη λέξη…") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.accentHelperChars) { ch ->
                                SuggestionChip(onClick = { onAppendAccent(ch) }, label = { Text(ch, fontWeight = FontWeight.Bold) })
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = onClearSpelling, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Clear, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Καθαρισμός")
                        }
                        Button(onClick = onCheckSpelling, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Έλεγχος")
                        }
                    }

                    state.spellingEvaluation?.let { eval ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (eval.isExactCorrect) Color(0xFF1B7A1B).copy(alpha = 0.16f) else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = eval.feedbackGreek, fontWeight = FontWeight.Bold)
                                Button(onClick = onNextSpelling, modifier = Modifier.fillMaxWidth()) {
                                    Text("Επόμενη Λέξη")
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onSelectStage(UnitLessonStage.DIALOGUE) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Συνέχεια στον Φωνητικό Διάλογο Ενότητας")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }

            UnitLessonStage.DIALOGUE -> {
                Text(
                    text = "Φωνητικός Διάλογος: ${unit.dialogueScenario.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                state.dialogueMessages.forEach { msg ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = msg.targetText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onSpeak(msg.targetText, false) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                }
                            }
                            Text(text = msg.translationOrFeedback, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (state.dialogueCompleted) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B7A1B).copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "🎉 Ολοκλήρωσες την Ενότητα ${unit.unitNumber}! Η επόμενη ενότητα ξεκλειδώθηκε.",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Button(onClick = onCloseUnit, modifier = Modifier.fillMaxWidth()) {
                                Text("Επιστροφή στο Μονοπάτι")
                            }
                        }
                    }
                } else {
                    val turn = unit.dialogueScenario.turns.getOrNull(state.dialogueTurnIndex)
                    if (turn != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Αποστολή: ${turn.userPromptGreek}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandTeal,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onToggleDialogueHint) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (state.showDialogueHint) "Απόκρυψη" else "Βοήθεια")
                            }
                        }
                        if (state.showDialogueHint) {
                            Text(text = "Πες: «${turn.expectedUserTarget}»", fontWeight = FontWeight.SemiBold)
                            Text(text = "[ ${turn.userPhoneticGuide} ]", fontStyle = FontStyle.Italic, style = MaterialTheme.typography.bodySmall)
                        }

                        state.speechError?.let { err ->
                            Text(text = err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }

                        Button(
                            onClick = onToggleMic,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 50.dp)
                        ) {
                            Icon(if (state.isListeningMic) Icons.Rounded.Stop else Icons.Rounded.Mic, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (state.isListeningMic) "Σε ακούω… Πάτησε για τέλος"
                                else "Απάντησε με Φωνή (${state.activeLanguage.bcp47Tag})"
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = state.typedDialogueReply,
                                onValueChange = onTypedDialogueChange,
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Ή γράψε την απάντηση…") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            FilledTonalButton(onClick = onSubmitTypedDialogue, enabled = state.typedDialogueReply.isNotBlank()) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}
