package com.falalingua.app.ui.dictionary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.data.translation.ModelDownloadStatus
import com.falalingua.app.data.translation.TranslationDirection
import com.falalingua.app.domain.model.DictionaryCategory
import com.falalingua.app.domain.model.DictionaryEntry

@Composable
fun DictionaryRoute(
    viewModel: DictionaryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DictionaryScreen(
        state = state,
        onQueryChange = viewModel::updateSearchQuery,
        onSelectCategory = viewModel::selectCategory,
        onDownloadPack = viewModel::downloadOfflinePack,
        onTranslateGoogle = viewModel::translateQueryWithGoogle,
        onSpeak = { text, slow -> viewModel.speak(text, slow) },
        onSaveEntry = viewModel::saveEntryToMyDeck,
        onSaveGoogleResult = viewModel::saveGoogleResultToMyDeck
    )
}

@Composable
fun DictionaryScreen(
    state: DictionaryUiState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (DictionaryCategory) -> Unit,
    onDownloadPack: () -> Unit,
    onTranslateGoogle: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onSaveEntry: (DictionaryEntry) -> Unit,
    onSaveGoogleResult: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Αναζήτηση λέξης στα Ελληνικά ή ${state.activeLanguage.shortLabel}…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Αναζήτηση") },
                trailingIcon = {
                    if (state.searchQuery.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Καθαρισμός")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )
        }

        // Google ML Kit Offline Translate Status + Instant Lookup for ANY word
        if (state.searchQuery.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onTranslateGoogle,
                            enabled = !state.isTranslating,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                        ) {
                            if (state.isTranslating) {
                                CircularProgressIndicator(strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Translate, contentDescription = "Μετάφραση")
                                Spacer(Modifier.width(8.dp))
                                Text("Μετάφραση «${state.searchQuery.trim()}» με Google")
                            }
                        }

                        if (state.modelStatus is ModelDownloadStatus.NotDownloaded) {
                            FilledTonalButton(
                                onClick = onDownloadPack,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = "Λήψη Offline")
                                Spacer(Modifier.width(6.dp))
                                Text("Λήψη Offline Λεξικού Google (EL↔${state.activeLanguage.mlKitCode.uppercase()})")
                            }
                        }

                        state.translationError?.let { err ->
                            Text(text = err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }

                        if (state.googleTranslationResult.isNotBlank()) {
                            val targetTextToSpeak = if (state.direction == TranslationDirection.GREEK_TO_TARGET) {
                                state.googleTranslationResult
                            } else {
                                state.searchQuery
                            }
                            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = state.googleTranslationResult,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = { onSpeak(targetTextToSpeak, false) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Ακρόαση")
                                            Spacer(Modifier.width(6.dp))
                                            Text("Άκουσε")
                                        }
                                        OutlinedButton(
                                            onClick = onSaveGoogleResult,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Αποθήκευση")
                                            Spacer(Modifier.width(6.dp))
                                            Text("Αποθήκευση")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        state.savedBanner?.let { banner ->
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = banner,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DictionaryCategory.entries) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.displayTitle) }
                    )
                }
            }
        }

        item {
            Text(
                text = "Ενσωματωμένο Λεξιλόγιο (${state.entries.size} λέξεις)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(state.entries, key = { it.id }) { entry ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.displayWithArticle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "[ ${entry.phoneticGuide} ] • ${entry.partOfSpeech}",
                                style = MaterialTheme.typography.labelSmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = entry.greekTranslation,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (entry.exampleSentence.isNotBlank()) {
                        Text(
                            text = "«${entry.exampleSentence}»",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onSpeak(entry.word, false) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Ακρόαση")
                            Spacer(Modifier.width(4.dp))
                            Text("Ακρόαση")
                        }
                        OutlinedButton(
                            onClick = { onSpeak(entry.word, true) },
                            modifier = Modifier.weight(0.85f)
                        ) {
                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Αργά")
                        }
                        OutlinedButton(
                            onClick = { onSaveEntry(entry) },
                            modifier = Modifier.weight(0.85f)
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Αποθήκευση")
                        }
                    }
                }
            }
        }
    }
}
