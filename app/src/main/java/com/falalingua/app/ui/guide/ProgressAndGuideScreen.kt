package com.falalingua.app.ui.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.falalingua.app.domain.model.PhoneticRule

@Composable
fun ProgressAndGuideRoute(
    viewModel: ProgressAndGuideViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProgressAndGuideScreen(
        state = state,
        onSelectVoice = viewModel::selectVoice,
        onTestVoice = viewModel::testVoiceLoud,
        onToggleAutoBoost = viewModel::toggleAutoBoostVolume,
        onOpenTtsSettings = viewModel::openSystemTtsSettings,
        onSpeakNormal = { viewModel.speakExample(it, slow = false) },
        onSpeakSlow = { viewModel.speakExample(it, slow = true) }
    )
}

@Composable
fun ProgressAndGuideScreen(
    state: ProgressAndGuideUiState,
    onSelectVoice: (String) -> Unit,
    onTestVoice: () -> Unit,
    onToggleAutoBoost: (Boolean) -> Unit,
    onOpenTtsSettings: () -> Unit,
    onSpeakNormal: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Κατακτημένες",
                    value = "${state.masteredCount}/${state.totalPhrases}",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Μέσο Σκορ",
                    value = "${state.averageBestScore}%",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Επανάληψη",
                    value = "${state.dueForReviewCount}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ρυθμίσεις Φωνής & Ήχου (${state.activeLanguage.bcp47Tag})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Αυτόματη ενίσχυση έντασης πολυμέσων",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Κρατάει δυνατά την ένταση φωνής κατά την εκφώνηση.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.autoBoostVolume,
                            onCheckedChange = onToggleAutoBoost
                        )
                    }

                    Text(
                        text = if (state.isVoiceMissing) {
                            "Λείπει πακέτο φωνής ${state.activeLanguage.greekDisplayName} στη συσκευή — πάτησε «Ρυθμίσεις TTS» για λήψη ή διάλεξε άλλη φωνή."
                        } else {
                            "Μηχανή εκφώνησης έτοιμη (${if (state.isTtsReady) "Ενεργή" else "Φόρτωση…"})."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onTestVoice,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Δοκιμή & Μέγιστο")
                        }
                        OutlinedButton(
                            onClick = onOpenTtsSettings,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Ρυθμίσεις TTS")
                        }
                    }

                    if (state.availableVoices.isNotEmpty()) {
                        Text(
                            text = "Διαθέσιμες Φωνές Συσκευής:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.availableVoices, key = { it.id }) { voice ->
                                FilterChip(
                                    selected = voice.id == state.selectedVoiceId,
                                    onClick = { onSelectVoice(voice.id) },
                                    label = { Text(voice.displayName) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Μυστικά Προφοράς: ${state.activeLanguage.greekDisplayName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(state.phoneticRules, key = { it.id }) { rule ->
            PhoneticRuleCard(
                rule = rule,
                onSpeakNormal = { onSpeakNormal(rule.exampleTarget) },
                onSpeakSlow = { onSpeakSlow(rule.exampleTarget) }
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun PhoneticRuleCard(
    rule: PhoneticRule,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = rule.symbolTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = rule.ruleSummary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = rule.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = rule.exampleTarget,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "[ ${rule.examplePhonetic} ]",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = rule.exampleGreek,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onSpeakNormal,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Ακρόαση")
                    Spacer(Modifier.width(6.dp))
                    Text("Άκουσε")
                }
                OutlinedButton(
                    onClick = onSpeakSlow,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Αργά")
                    Spacer(Modifier.width(6.dp))
                    Text("Αργά")
                }
            }
        }
    }
}
