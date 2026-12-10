package com.falalingua.app.ui.review

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.falalingua.app.data.translation.ModelDownloadStatus
import com.falalingua.app.ui.components.PronunciationFeedbackCard
import com.falalingua.app.ui.theme.BrandCoral
import com.falalingua.app.ui.theme.BrandTeal

@Composable
fun ReviewAndBankRoute(
    viewModel: ReviewAndBankViewModel = hiltViewModel()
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

    val onToggleMic = {
        if (hasAudioPermission) viewModel.toggleMic()
        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    ReviewAndBankScreen(
        state = state,
        onSelectMode = viewModel::selectMode,
        onSpeak = viewModel::speak,
        onToggleReveal = viewModel::toggleRevealSrsAnswer,
        onNextSrs = viewModel::nextSrsItem,
        onToggleMic = onToggleMic,
        onGenerateDrill = viewModel::generateNewDynamicDrill,
        onSelectUnitFilter = viewModel::selectUnitFilter,
        onWordSearchChange = viewModel::updateWordSearch,
        onDownloadPack = viewModel::downloadOfflinePack,
        onLookupGoogle = viewModel::lookupAndSaveWordWithGoogle
    )
}

@Composable
fun ReviewAndBankScreen(
    state: ReviewAndBankUiState,
    onSelectMode: (ReviewMode) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onToggleReveal: () -> Unit,
    onNextSrs: () -> Unit,
    onToggleMic: () -> Unit,
    onGenerateDrill: () -> Unit,
    onSelectUnitFilter: (Int) -> Unit,
    onWordSearchChange: (String) -> Unit,
    onDownloadPack: () -> Unit,
    onLookupGoogle: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ReviewMode.entries) { m ->
                    val label = if (m == ReviewMode.CLINIC) {
                        "${m.title} (${state.weakPhrases.size})"
                    } else if (m == ReviewMode.WORD_BANK) {
                        "Word-Bank (${state.totalLanguageWords})"
                    } else {
                        m.title
                    }
                    FilterChip(
                        selected = state.mode == m,
                        onClick = { onSelectMode(m) },
                        label = { Text(label) }
                    )
                }
            }
        }

        when (state.mode) {
            ReviewMode.SPOKEN_SRS, ReviewMode.CLINIC -> {
                item {
                    val phrase = state.activeSrsPhrase
                    if (phrase == null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = if (state.mode == ReviewMode.CLINIC) {
                                    "Δεν έχεις δύσκολες προφορές (< 80%) αυτή τη στιγμή. Συνέχισε έτσι!"
                                } else {
                                    "Όλες οι κάρτες επανάληψης είναι ενημερωμένες!"
                                },
                                modifier = Modifier.padding(24.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                        text = "Ενεργή Ανάκληση με Φωνή (Ενότητα ${phrase.unit})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandTeal,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Πες στα ${state.activeLanguage.shortLabel}:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = phrase.greekTranslation,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )

                                    if (state.isSrsAnswerRevealed) {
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
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilledTonalButton(onClick = { onSpeak(phrase.targetText, false) }, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Άκουσε")
                                            }
                                            OutlinedButton(onClick = { onSpeak(phrase.targetText, true) }, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Αργά")
                                            }
                                        }
                                    } else {
                                        OutlinedButton(onClick = onToggleReveal, modifier = Modifier.fillMaxWidth()) {
                                            Icon(Icons.Rounded.Visibility, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Αποκάλυψη απάντησης")
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    onClick = onToggleMic,
                                    shape = CircleShape,
                                    color = if (state.isListeningMic) BrandCoral else BrandTeal,
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (state.isListeningMic) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                            contentDescription = "Μίλα",
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (state.isListeningMic) {
                                        state.livePartialSpeech.ifBlank { "Σε ακούω…" }
                                    } else {
                                        "Πάτησε το μικρόφωνο και πες τη φράση"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                state.speechError?.let { err ->
                                    Text(text = err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                }
                            }

                            state.pronunciationResult?.let { res ->
                                PronunciationFeedbackCard(result = res, languageTag = state.activeLanguage.bcp47Tag)
                            }
                            state.semanticNote?.let { note ->
                                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                                    Text(text = "🤖 $note", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                }
                            }

                            Button(onClick = onNextSrs, modifier = Modifier.fillMaxWidth()) {
                                Text("Επόμενη Κάρτα Επανάληψης")
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            }

            ReviewMode.DYNAMIC_ML -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandCoral)
                                    Text(
                                        text = "Δυναμική Άσκηση Google ML Kit",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Συνδυάζει λέξεις από τις ξεκλειδωμένες ενότητες σε νέες προτάσεις ώστε να μην εξαντλείται ποτέ η ύλη.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = onGenerateDrill,
                                    enabled = !state.isGeneratingDrill,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (state.isGeneratingDrill) {
                                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                    } else {
                                        Text("Παραγωγή Νέας Πρότασης")
                                    }
                                }
                            }
                        }

                        state.dynamicDrill?.let { drill ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(text = drill.sourceRecipe, style = MaterialTheme.typography.labelSmall, color = BrandTeal)
                                    Text(text = drill.targetSentence, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(text = "Μετάφραση Google: ${drill.greekMeaning}", style = MaterialTheme.typography.bodyMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { onSpeak(drill.targetSentence, false) }, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                            Spacer(Modifier.width(4.dp))
                                            Text("Άκουσε")
                                        }
                                        FilledTonalButton(onClick = { onSpeak(drill.targetSentence, true) }, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null)
                                            Spacer(Modifier.width(4.dp))
                                            Text("Αργά")
                                        }
                                    }
                                    Button(onClick = onToggleMic, modifier = Modifier.fillMaxWidth()) {
                                        Icon(if (state.isListeningMic) Icons.Rounded.Stop else Icons.Rounded.Mic, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (state.isListeningMic) "Σε ακούω…" else "Πες την πρόταση στο μικρόφωνο")
                                    }
                                }
                            }
                        }

                        state.pronunciationResult?.let { res ->
                            PronunciationFeedbackCard(result = res, languageTag = state.activeLanguage.bcp47Tag)
                        }
                    }
                }
            }

            ReviewMode.WORD_BANK -> {
                item {
                    OutlinedTextField(
                        value = state.wordSearchQuery,
                        onValueChange = onWordSearchChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Αναζήτηση στις ${state.totalLanguageWords} λέξεις ή μετάφραση Google…") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (state.wordSearchQuery.isNotBlank()) {
                                IconButton(onClick = { onWordSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                if (state.wordSearchQuery.isNotBlank()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onLookupGoogle,
                                    enabled = !state.isLookingUpGoogle,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Translate, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Μετάφραση Google & Προσθήκη στο SRS")
                                }
                                if (state.modelStatus is ModelDownloadStatus.NotDownloaded) {
                                    FilledTonalButton(onClick = onDownloadPack, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Rounded.CloudDownload, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Λήψη Offline Λεξικού Google")
                                    }
                                }
                                if (state.googleLookupResult.isNotBlank()) {
                                    Text(text = "Αποτέλεσμα: ${state.googleLookupResult}", fontWeight = FontWeight.Bold)
                                }
                                state.savedBanner?.let { banner ->
                                    Text(text = banner, style = MaterialTheme.typography.bodySmall, color = BrandTeal, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    val maxUnitCount = if (state.activeLanguage.code == "PORTUGUESE_PT") 12 else 6
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = state.selectedUnitFilter == 0,
                                onClick = { onSelectUnitFilter(0) },
                                label = { Text("Όλες (${state.totalLanguageWords})") }
                            )
                        }
                        items((1..maxUnitCount).toList()) { u ->
                            FilterChip(
                                selected = state.selectedUnitFilter == u,
                                onClick = { onSelectUnitFilter(u) },
                                label = { Text("Unit $u") }
                            )
                        }
                    }
                }

                items(state.filteredWords, key = { it.id }) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.displayWithArticle}  •  Unit ${entry.unit}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "[ ${entry.phoneticGuide} ] • ${entry.phoneticXray}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontStyle = FontStyle.Italic,
                                        color = BrandTeal
                                    )
                                }
                                Text(
                                    text = entry.greekTranslation,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (entry.cognitiveBridge.isNotBlank()) {
                                Text(text = entry.cognitiveBridge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(onClick = { onSpeak(entry.word, false) }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Άκουσε")
                                }
                                OutlinedButton(onClick = { onSpeak(entry.word, true) }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Αργά")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
