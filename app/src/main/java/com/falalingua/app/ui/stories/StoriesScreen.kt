package com.falalingua.app.ui.stories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.domain.model.MiniStory

@Composable
fun StoriesRoute(
    viewModel: StoriesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StoriesScreen(
        state = state,
        onSelectStory = viewModel::selectStory,
        onToggleTranslations = viewModel::toggleTranslations,
        onSetRate = viewModel::setSpeechRate,
        onPlayFullStory = viewModel::playFullStory,
        onPlaySentence = viewModel::playSentence,
        onTapWord = viewModel::onWordTapped,
        onSelectAnswer = viewModel::selectAnswer
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesScreen(
    state: StoriesUiState,
    onSelectStory: (MiniStory) -> Unit,
    onToggleTranslations: () -> Unit,
    onSetRate: (Float) -> Unit,
    onPlayFullStory: () -> Unit,
    onPlaySentence: (String) -> Unit,
    onTapWord: (String) -> Unit,
    onSelectAnswer: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(state.stories, key = { it.id }) { story ->
                FilterChip(
                    selected = story.id == state.selectedStory?.id,
                    onClick = { onSelectStory(story) },
                    label = { Text("${story.level.code} • ${story.title}") }
                )
            }
        }

        val story = state.selectedStory ?: return

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = story.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = story.greekTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(onClick = onToggleTranslations) {
                        Icon(
                            imageVector = if (state.showTranslations) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Μετάφραση",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.showTranslations) "Απόκρυψη" else "Μετάφραση")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(0.75f to "0.75x", 0.90f to "0.90x", 1.10f to "1.10x").forEach { (rate, label) ->
                        FilterChip(
                            selected = state.speechRate == rate,
                            onClick = { onSetRate(rate) },
                            label = { Text(label) }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = onPlayFullStory) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Ακρόαση ιστορίας")
                        Spacer(Modifier.width(4.dp))
                        Text("Όλη")
                    }
                }

                Text(
                    text = "Πάτησε οποιαδήποτε λέξη για άμεση ακρόαση & μετάφραση (Google ML Kit):",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                story.sentences.forEach { sentence ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FlowRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    sentence.targetText.split(" ").forEach { word ->
                                        Text(
                                            text = word,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.clickable { onTapWord(word) }
                                        )
                                    }
                                }
                                FilledTonalIconButton(
                                    onClick = { onPlaySentence(sentence.targetText) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Ακρόαση πρότασης",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            if (state.showTranslations) {
                                Text(
                                    text = sentence.greekTranslation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        state.tappedWord?.let { word ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Λέξη: «$word»",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (state.isTranslatingWord) "Μετάφραση…" else state.tappedWordTranslation.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Text(
            text = "Ερωτήσεις Κατανόησης",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        story.questions.forEach { q ->
            val chosen = state.selectedAnswers[q.id]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = q.questionGreek,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    q.options.forEachIndexed { idx, opt ->
                        val isChosen = chosen == idx
                        val isCorrect = idx == q.correctOptionIndex
                        val bg = when {
                            chosen == null -> MaterialTheme.colorScheme.surface
                            isCorrect -> Color(0xFF1B7A1B).copy(alpha = 0.18f)
                            isChosen -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        OutlinedCard(
                            onClick = { onSelectAnswer(q.id, idx) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.outlinedCardColors(containerColor = bg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
