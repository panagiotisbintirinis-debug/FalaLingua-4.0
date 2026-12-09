package com.falalingua.app.ui.foundations

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.domain.model.DictionaryCategory
import com.falalingua.app.ui.components.PronunciationFeedbackCard

@Composable
fun FoundationsRoute(
    initialStage: FoundationStage? = null,
    viewModel: FoundationsViewModel = hiltViewModel()
) {
    androidx.compose.runtime.LaunchedEffect(initialStage) {
        if (initialStage != null) {
            viewModel.selectStage(initialStage)
        }
    }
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
        if (granted) viewModel.toggleWordMic()
    }

    FoundationsScreen(
        state = state,
        onSelectStage = viewModel::selectStage,
        onSelectCategory = viewModel::selectCategory,
        onSpeak = { text, slow -> viewModel.speak(text, slow) },
        onToggleWordMeaning = viewModel::toggleWordMeaning,
        onNextWord = viewModel::nextWord,
        onPrevWord = viewModel::previousWord,
        onToggleWordMic = {
            if (hasAudioPermission) viewModel.toggleWordMic()
            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        },
        onSelectSpellingMode = viewModel::selectSpellingMode,
        onTapTile = viewModel::tapScrambledTile,
        onRemoveTile = viewModel::removeSelectedTile,
        onUpdateTypedSpelling = viewModel::updateTypedSpelling,
        onAppendAccent = viewModel::appendAccentChar,
        onClearSpelling = viewModel::clearSpellingInput,
        onCheckSpelling = viewModel::checkSpelling,
        onNextSpelling = viewModel::nextSpellingWord
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoundationsScreen(
    state: FoundationsUiState,
    onSelectStage: (FoundationStage) -> Unit,
    onSelectCategory: (DictionaryCategory) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onToggleWordMeaning: () -> Unit,
    onNextWord: () -> Unit,
    onPrevWord: () -> Unit,
    onToggleWordMic: () -> Unit,
    onSelectSpellingMode: (SpellingInputMode) -> Unit,
    onTapTile: (LetterTile) -> Unit,
    onRemoveTile: (LetterTile) -> Unit,
    onUpdateTypedSpelling: (String) -> Unit,
    onAppendAccent: (String) -> Unit,
    onClearSpelling: () -> Unit,
    onCheckSpelling: () -> Unit,
    onNextSpelling: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 3-Stage Stepper Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FoundationStage.entries.forEach { st ->
                FilterChip(
                    selected = state.stage == st,
                    onClick = { onSelectStage(st) },
                    label = { Text(st.title, maxLines = 1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (state.stage) {
            FoundationStage.ALPHABET -> {
                Text(
                    text = "Ξεκίνα από τους βασικούς ήχους & τόνους (${state.activeLanguage.shortLabel}):",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                state.alphabetItems.forEach { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = item.symbol,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.titleGreek,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.explanationGreek,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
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
                                            text = "${item.exampleWord}  —  ${item.exampleGreek}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "[ ${item.examplePhonetic} ]",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilledTonalButton(onClick = { onSpeak(item.exampleWord, false) }) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Ακρόαση")
                                        }
                                        OutlinedButton(onClick = { onSpeak(item.exampleWord, true) }) {
                                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Αργά")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FoundationStage.WORDS -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(DictionaryCategory.entries.filter { it != DictionaryCategory.ALL }) { cat ->
                        FilterChip(
                            selected = state.selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.displayTitle) }
                        )
                    }
                }

                val word = state.currentWord
                if (word != null) {
                    Text(
                        text = "Λέξη ${state.currentWordIndex + 1} από ${state.words.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AssistChip(onClick = {}, label = { Text(word.partOfSpeech) })

                            Text(
                                text = word.displayWithArticle,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "[ ${word.phoneticGuide} ]",
                                style = MaterialTheme.typography.titleMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (state.showWordMeaning) word.greekTranslation else "Πάτησε το μάτι για σημασία",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (state.showWordMeaning) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                IconButton(onClick = onToggleWordMeaning) {
                                    Icon(
                                        imageVector = if (state.showWordMeaning) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Σημασία"
                                    )
                                }
                            }

                            if (word.exampleSentence.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = "Παράδειγμα: ${word.exampleSentence}",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onSpeak(word.word, false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Ακρόαση")
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ακρόαση")
                                }
                                FilledTonalButton(
                                    onClick = { onSpeak(word.word, true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Αργά")
                                    Spacer(Modifier.width(6.dp))
                                    Text("Αργά")
                                }
                            }
                        }
                    }

                    // Single-Word Pronunciation Mic
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onToggleWordMic,
                            shape = CircleShape,
                            color = if (state.isListeningMic) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(68.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isListeningMic) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = "Πες τη λέξη",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Text(
                            text = when {
                                state.isListeningMic && state.livePartialSpeech.isNotBlank() -> "«${state.livePartialSpeech}»"
                                state.isListeningMic -> "Σε ακούω… Πες «${word.word}»"
                                else -> "Πάτησε για να προφέρεις τη λέξη"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.speechError?.let { err ->
                            Text(text = err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    state.wordPronunciationResult?.let { res ->
                        PronunciationFeedbackCard(result = res, languageTag = state.activeLanguage.bcp47Tag)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPrevWord,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Προηγούμενη")
                            Spacer(Modifier.width(6.dp))
                            Text("Προηγούμενη")
                        }
                        Button(
                            onClick = onNextWord,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Επόμενη")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Επόμενη")
                        }
                    }
                }
            }

            FoundationStage.SPELLING -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Σερί Ορθογραφίας: ${state.spellingStreak} • Σωστές: ${state.spellingCorrectCount}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpellingInputMode.entries.forEach { m ->
                        FilterChip(
                            selected = state.spellingMode == m,
                            onClick = { onSelectSpellingMode(m) },
                            label = { Text(m.title) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val entry = state.spellingEntry
                if (entry != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Γράψε στα ${state.activeLanguage.shortLabel} τη λέξη:",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = entry.greekTranslation,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onSpeak(entry.word, false) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Ακρόαση")
                                    Spacer(Modifier.width(6.dp))
                                    Text("Άκουσε")
                                }
                                FilledTonalButton(
                                    onClick = { onSpeak(entry.word, true) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Αργά")
                                    Spacer(Modifier.width(6.dp))
                                    Text("Αργά")
                                }
                            }
                        }
                    }

                    if (state.spellingMode == SpellingInputMode.TILES) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 68.dp)
                        ) {
                            if (state.selectedTiles.isEmpty()) {
                                Text(
                                    text = "Πάτησε τα γράμματα με τη σωστή σειρά…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                FlowRow(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    state.selectedTiles.forEach { tile ->
                                        AssistChip(
                                            onClick = { onRemoveTile(tile) },
                                            label = { Text(tile.char.toString(), fontWeight = FontWeight.Bold) }
                                        )
                                    }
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
                            placeholder = { Text("Γράψε τη λέξη εδώ…") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )
                        // Quick-insert Accents Row
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.accentHelperChars) { ch ->
                                SuggestionChip(
                                    onClick = { onAppendAccent(ch) },
                                    label = { Text(ch, fontWeight = FontWeight.Bold) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClearSpelling,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Καθαρισμός")
                            Spacer(Modifier.width(6.dp))
                            Text("Καθαρισμός")
                        }
                        Button(
                            onClick = onCheckSpelling,
                            enabled = (state.spellingMode == SpellingInputMode.TILES && state.selectedTiles.isNotEmpty()) ||
                                (state.spellingMode == SpellingInputMode.KEYBOARD && state.typedSpelling.isNotBlank()),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "Έλεγχος")
                            Spacer(Modifier.width(6.dp))
                            Text("Έλεγχος")
                        }
                    }

                    state.spellingEvaluation?.let { eval ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (eval.isExactCorrect) {
                                    Color(0xFF1B7A1B).copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.errorContainer
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = eval.feedbackGreek,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    eval.letterChecks.forEach { lc ->
                                        val bg = when {
                                            lc.isExactMatch -> Color(0xFF1B7A1B).copy(alpha = 0.22f)
                                            lc.isBaseLetterMatch -> Color(0xFFD97706).copy(alpha = 0.25f)
                                            else -> MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                                        }
                                        Surface(shape = RoundedCornerShape(8.dp), color = bg) {
                                            Text(
                                                text = lc.expectedChar.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = onNextSpelling,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Επόμενη Λέξη")
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Επόμενη")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
