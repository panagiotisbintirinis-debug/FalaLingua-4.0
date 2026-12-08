package com.falalingua.app.ui.practice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.R
import com.falalingua.app.domain.model.LessonCategory
import com.falalingua.app.ui.components.PronunciationFeedbackCard

@Composable
fun PracticeRoute(
    viewModel: PracticeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
        if (granted) {
            viewModel.toggleMicrophone()
        }
    }

    PracticeScreen(
        state = uiState,
        hasAudioPermission = hasAudioPermission,
        onRequestPermission = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
        onSelectCategory = viewModel::selectCategory,
        onSearchQueryChange = viewModel::updateSearchQuery,
        onToggleTranslation = viewModel::toggleTranslationVisibility,
        onToggleFavorite = viewModel::toggleFavoriteCurrent,
        onTypedInputChange = viewModel::updateTypedInput,
        onSubmitTyped = viewModel::submitTypedAnswer,
        onPlayNormal = { viewModel.playAudio(slow = false) },
        onPlaySlow = { viewModel.playAudio(slow = true) },
        onToggleMic = {
            if (hasAudioPermission) {
                viewModel.toggleMicrophone()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        onNext = viewModel::nextPhrase,
        onPrevious = viewModel::previousPhrase,
        onOpenTtsSettings = viewModel::openTtsSettings
    )
}

@Composable
fun PracticeScreen(
    state: PracticeUiState,
    hasAudioPermission: Boolean,
    onRequestPermission: () -> Unit,
    onSelectCategory: (LessonCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTypedInputChange: (String) -> Unit,
    onSubmitTyped: () -> Unit,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
    onToggleMic: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (state.isVoiceMissing) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Δεν βρέθηκε φωνή ${state.activeLanguage.greekDisplayName}. Κατέβασέ τη από τις ρυθμίσεις TTS.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onOpenTtsSettings) {
                        Text(text = stringResource(R.string.open_tts_settings))
                    }
                }
            }
        }

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Αναζήτηση σε ${state.activeLanguage.shortLabel} ή Ελληνικά…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Αναζήτηση") },
            trailingIcon = {
                if (state.searchQuery.isNotBlank()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Καθαρισμός")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(LessonCategory.entries) { category ->
                FilterChip(
                    selected = state.selectedCategory == category,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category.displayTitle) }
                )
            }
        }

        if (state.phrases.isNotEmpty()) {
            val progress = state.completedCount.toFloat() / state.phrases.size.toFloat()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Φράση ${state.currentIndex + 1} από ${state.phrases.size}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "Κατακτημένες: ${state.completedCount}/${state.phrases.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )
            }
        }

        val phrase = state.currentPhrase
        if (phrase == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "Δεν βρέθηκαν φράσεις για αυτό το φίλτρο. Μπορείς να προσθέσεις νέες από την καρτέλα Google!",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = {},
                            label = { Text("${phrase.level.code} • ${phrase.category.displayTitle}") }
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (phrase.bestScore > 0) {
                                Text(
                                    text = "${phrase.bestScore}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = onToggleFavorite) {
                                Icon(
                                    imageVector = if (phrase.isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Αγαπημένο",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Text(
                        text = phrase.targetText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "[ ${phrase.phoneticGuide} ]",
                        style = MaterialTheme.typography.titleMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.showTranslation) {
                                phrase.greekTranslation
                            } else {
                                "Μετάφραση κρυφή (λειτουργία Flashcard)"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (state.showTranslation) FontWeight.Medium else FontWeight.Normal,
                            color = if (state.showTranslation) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onToggleTranslation) {
                            Icon(
                                imageVector = if (state.showTranslation) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Εμφάνιση/Απόκρυψη μετάφρασης"
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "💡 ${phrase.culturalNote}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onPlayNormal,
                            enabled = state.isTtsReady,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.listen_normal)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.listen_normal))
                        }

                        FilledTonalButton(
                            onClick = onPlaySlow,
                            enabled = state.isTtsReady,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SlowMotionVideo,
                                contentDescription = stringResource(R.string.listen_slow)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.listen_slow))
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!hasAudioPermission) {
                    Text(
                        text = stringResource(R.string.mic_permission_required),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(onClick = onRequestPermission) {
                        Text(text = stringResource(R.string.grant_permission))
                    }
                }

                val pulseScale by animateFloatAsState(
                    targetValue = if (state.isListeningMic) {
                        1f + (state.micVolumeDb.coerceIn(0f, 12f) * 0.02f)
                    } else {
                        1f
                    },
                    label = "micPulse"
                )

                Box(contentAlignment = Alignment.Center) {
                    Surface(
                        onClick = onToggleMic,
                        shape = CircleShape,
                        color = if (state.isListeningMic) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier
                            .size(74.dp)
                            .scale(pulseScale)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (state.isListeningMic) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = stringResource(R.string.tap_to_speak),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                Text(
                    text = when {
                        state.isListeningMic && state.livePartialSpeech.isNotBlank() ->
                            "«${state.livePartialSpeech}»"
                        state.isListeningMic -> "Σε ακούω… Μίλα στα ${state.activeLanguage.shortLabel}"
                        else -> stringResource(R.string.tap_to_speak)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (state.isListeningMic) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (state.isListeningMic) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center
                )

                state.speechErrorMessage?.let { errorMsg ->
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.typedInput,
                    onValueChange = onTypedInputChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ή γράψε τη φράση στα ${state.activeLanguage.shortLabel}…") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                FilledTonalButton(
                    onClick = onSubmitTyped,
                    enabled = state.typedInput.isNotBlank(),
                    modifier = Modifier.defaultMinSize(minHeight = 52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Υποβολή")
                }
            }

            state.pronunciationResult?.let { result ->
                PronunciationFeedbackCard(
                    result = result,
                    languageTag = state.activeLanguage.bcp47Tag
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.previous_phrase)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.previous_phrase))
                }

                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(text = stringResource(R.string.next_phrase))
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = stringResource(R.string.next_phrase)
                    )
                }
            }
        }
    }
}
