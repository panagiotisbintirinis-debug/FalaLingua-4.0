package com.falalingua.app.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.ui.components.PronunciationFeedbackCard
import com.falalingua.app.ui.foundations.FoundationStage
import com.falalingua.app.ui.theme.BrandCoral
import com.falalingua.app.ui.theme.BrandNavy
import com.falalingua.app.ui.theme.BrandTeal
import kotlin.math.sin

@Composable
fun HomeDashboardRoute(
    onOpenFoundationStage: (FoundationStage) -> Unit,
    onOpenStories: () -> Unit,
    onOpenDictionary: () -> Unit,
    viewModel: HomeDashboardViewModel = hiltViewModel()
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
        if (granted) viewModel.toggleQuickMic()
    }

    HomeDashboardScreen(
        state = state,
        onOpenFoundationStage = onOpenFoundationStage,
        onOpenStories = onOpenStories,
        onOpenDictionary = onOpenDictionary,
        onPlayStoryPreview = viewModel::playFeaturedStoryIntro,
        onSpeakQuickPhrase = { viewModel.speakCurrentQuickPhrase(slow = false) },
        onNextQuickPhrase = viewModel::nextQuickPhrase,
        onToggleQuickMic = {
            if (hasAudioPermission) viewModel.toggleQuickMic()
            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    )
}

@Composable
fun HomeDashboardScreen(
    state: HomeDashboardUiState,
    onOpenFoundationStage: (FoundationStage) -> Unit,
    onOpenStories: () -> Unit,
    onOpenDictionary: () -> Unit,
    onPlayStoryPreview: () -> Unit,
    onSpeakQuickPhrase: () -> Unit,
    onNextQuickPhrase: () -> Unit,
    onToggleQuickMic: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Quick-Start Strip ("Από το Μηδέν": Αλφάβητο, Λέξεις, Ορθογραφία)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickStartTile(
                title = "Αλφάβητο",
                subtitle = "Ήχοι & τόνοι",
                icon = Icons.Rounded.Abc,
                accentColor = BrandTeal,
                onClick = { onOpenFoundationStage(FoundationStage.ALPHABET) },
                modifier = Modifier.weight(1f)
            )
            QuickStartTile(
                title = "Λέξεις",
                subtitle = "1-προς-1",
                icon = Icons.Rounded.Style,
                accentColor = BrandNavy,
                onClick = { onOpenFoundationStage(FoundationStage.WORDS) },
                modifier = Modifier.weight(1f)
            )
            QuickStartTile(
                title = "Ορθογραφία",
                subtitle = "Γράψε σωστά",
                icon = Icons.Rounded.Spellcheck,
                accentColor = BrandCoral,
                onClick = { onOpenFoundationStage(FoundationStage.SPELLING) },
                modifier = Modifier.weight(1f)
            )
        }

        // 2. Featured Mini-Stories Card (Mockup Top Hero Section)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = null,
                    tint = BrandNavy,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Μικρές Ιστορίες / Mini-Stories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            val story = state.featuredStory
            Card(
                onClick = onOpenStories,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column {
                    // Scenic Illustrated Story Banner (Lisbon / Paris sunset gradient + rolling hills)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                    ) {
                        ScenicStoryBannerCanvas(
                            isPortuguese = state.activeLanguage == TargetLanguage.PORTUGUESE_PT,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Flag pill top-right
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "${state.activeLanguage.flagEmoji} 🇬🇷",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        // Center translucent Play Button
                        Surface(
                            onClick = onPlayStoryPreview,
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.45f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Ακρόαση Ιστορίας",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        // Story Title Overlay bottom-left
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = story?.title ?: "Uma manhã em Alfama",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "(${story?.greekTitle ?: "Ένα πρωινό στην Αλφάμα"})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    // Adaptive Speed Progress Strip inside Story Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val storyProgress = if (state.totalPhrasesCount > 0) {
                            (state.masteredPhrasesCount.toFloat() / state.totalPhrasesCount.toFloat()).coerceIn(0.15f, 1f)
                        } else {
                            0.25f
                        }
                        LinearProgressIndicator(
                            progress = { storyProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = BrandTeal,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "▶ 1.0x • Προοδευτική Ταχύτητα (Adaptive Speed)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Άνοιγμα Ιστοριών",
                                tint = BrandTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Listening & Speaking Quiz Widget (Mockup Center Hero with Waveforms + Glowing Mic)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = BrandTeal,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Listening & Speaking Quiz",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            val phrase = state.currentQuickPhrase
            val promptVerb = if (state.activeLanguage == TargetLanguage.PORTUGUESE_PT) "Πες / Fala:" else "Πες / Parle:"

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSpeakQuickPhrase() }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = BrandTeal.copy(alpha = 0.16f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                                tint = BrandTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = promptVerb,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "«${phrase?.targetText ?: "Bom dia, como está?"}»",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        phrase?.let {
                            Text(
                                text = "[ ${it.phoneticGuide} ]",
                                style = MaterialTheme.typography.labelSmall,
                                fontStyle = FontStyle.Italic,
                                color = BrandTeal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(onClick = onSpeakQuickPhrase) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Ακρόαση φράσης",
                            tint = BrandTeal
                        )
                    }
                    IconButton(onClick = onNextQuickPhrase) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Επόμενη φράση",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Glowing Mic flanked by Teal (Left) & Coral (Right) Sound Waveforms
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    WaveformVisualizer(
                        isActive = state.isListeningMic,
                        volumeDb = state.micVolumeDb,
                        barColor = BrandTeal,
                        phaseOffset = 0f,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    val pulse by animateFloatAsState(
                        targetValue = if (state.isListeningMic) {
                            1.04f + (state.micVolumeDb.coerceIn(0f, 12f) * 0.015f)
                        } else {
                            1f
                        },
                        label = "dashboardMicPulse"
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(92.dp)
                            .scale(pulse)
                    ) {
                        // Outer soft glow ring matching mockup
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            BrandTeal.copy(alpha = 0.25f),
                                            BrandCoral.copy(alpha = 0.25f)
                                        )
                                    )
                                )
                        )
                        // Inner gradient Mic button
                        Surface(
                            onClick = onToggleQuickMic,
                            shape = CircleShape,
                            color = Color.Transparent,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        if (state.isListeningMic) {
                                            listOf(BrandCoral, Color(0xFFD84315))
                                        } else {
                                            listOf(BrandTeal, Color(0xFF3FB8C4), BrandCoral.copy(alpha = 0.85f))
                                        }
                                    )
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isListeningMic) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = "Πάτησε για Ομιλία",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    WaveformVisualizer(
                        isActive = state.isListeningMic,
                        volumeDb = state.micVolumeDb,
                        barColor = BrandCoral,
                        phaseOffset = 1.6f,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                }

                Text(
                    text = when {
                        state.isListeningMic && state.livePartialSpeech.isNotBlank() ->
                            "«${state.livePartialSpeech}»"
                        state.isListeningMic -> "Σε ακούω… Μίλα στα ${state.activeLanguage.shortLabel}"
                        else -> "Πάτησε για Ομιλία • Tap to Speak"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = if (state.isListeningMic) BrandCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                state.speechError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }

            state.quickPronunciationResult?.let { result ->
                PronunciationFeedbackCard(
                    result = result,
                    languageTag = state.activeLanguage.bcp47Tag
                )
            }
        }

        // 4. Word-Bank / Λεξιλόγιο & Pronunciation Score Card (Mockup Bottom-Right Card)
        Card(
            onClick = onOpenDictionary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrandCoral.copy(alpha = 0.14f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = BrandCoral,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Word-Bank • Λεξιλόγιο",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${state.dictionaryWordCount} βασικές λέξεις + Google Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val displayScore = if (state.averagePronunciationScore > 0) {
                        "${state.averagePronunciationScore}%"
                    } else {
                        "${state.masteredPhrasesCount}/${state.totalPhrasesCount}"
                    }
                    Text(
                        text = displayScore,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandTeal
                    )
                }

                val statusLabel = when {
                    state.averagePronunciationScore >= 85 -> "Έξοχη Προφορά!"
                    state.averagePronunciationScore >= 60 -> "Πολύ καλή πρόοδος!"
                    else -> "Πάτησε για αναζήτηση λέξης & εξάσκηση"
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val barFill = if (state.averagePronunciationScore > 0) {
                    (state.averagePronunciationScore / 100f).coerceIn(0.08f, 1f)
                } else {
                    0.18f
                }
                LinearProgressIndicator(
                    progress = { barFill },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = BrandTeal,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }
        }
    }
}

@Composable
private fun QuickStartTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WaveformVisualizer(
    isActive: Boolean,
    volumeDb: Float,
    barColor: Color,
    phaseOffset: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveAnim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 700 else 2200),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val basePattern = remember {
        listOf(0.22f, 0.45f, 0.30f, 0.72f, 0.95f, 0.55f, 0.80f, 0.40f, 0.62f, 0.28f)
    }

    Canvas(modifier = modifier) {
        val barCount = basePattern.size
        val spacing = size.width / (barCount * 2f)
        val barWidth = spacing.coerceAtLeast(3.dp.toPx())
        val centerY = size.height / 2f
        val energy = if (isActive) (0.55f + (volumeDb.coerceIn(0f, 12f) / 18f)).coerceIn(0.55f, 1.0f) else 0.42f

        for (i in 0 until barCount) {
            val wave = ((sin(phase + phaseOffset + i * 0.65f) + 1f) * 0.5f)
            val fraction = (basePattern[i] * (0.55f + 0.45f * wave) * energy).coerceIn(0.14f, 0.96f)
            val barHeight = size.height * fraction
            val left = i * (size.width / barCount) + (size.width / barCount - barWidth) / 2f
            drawRoundRect(
                color = barColor.copy(alpha = if (isActive) 0.92f else 0.58f),
                topLeft = Offset(left, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
private fun ScenicStoryBannerCanvas(
    isPortuguese: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Sky gradient (warm Mediterranean sunset for PT, soft twilight lavender-gold for FR)
        val skyColors = if (isPortuguese) {
            listOf(Color(0xFF1F6E8C), Color(0xFF4FB3BF), Color(0xFFF6C28B))
        } else {
            listOf(Color(0xFF284B7A), Color(0xFF6B8EBF), Color(0xFFF5B895))
        }
        drawRect(brush = Brush.verticalGradient(skyColors))

        // Sun
        drawCircle(
            color = Color(0xFFFFE5A5).copy(alpha = 0.85f),
            radius = h * 0.22f,
            center = Offset(w * 0.72f, h * 0.34f)
        )

        // Distant mountain range
        val backHill = Path().apply {
            moveTo(0f, h * 0.72f)
            quadraticTo(w * 0.25f, h * 0.40f, w * 0.52f, h * 0.66f)
            quadraticTo(w * 0.78f, h * 0.44f, w, h * 0.62f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backHill, color = Color(0xFF1B5B6E).copy(alpha = 0.65f))

        // Foreground rolling hill
        val frontHill = Path().apply {
            moveTo(0f, h * 0.80f)
            quadraticTo(w * 0.32f, h * 0.58f, w * 0.65f, h * 0.78f)
            quadraticTo(w * 0.85f, h * 0.68f, w, h * 0.75f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontHill, color = Color(0xFF133C55).copy(alpha = 0.82f))
    }
}
