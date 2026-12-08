package com.falalingua.app.ui.translate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.data.translation.ModelDownloadStatus
import com.falalingua.app.data.translation.TranslationDirection

@Composable
fun GoogleTranslateRoute(
    viewModel: GoogleTranslateViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GoogleTranslateScreen(
        state = state,
        onInputChange = viewModel::updateInput,
        onSwapDirection = viewModel::swapDirection,
        onDownloadPack = viewModel::downloadOfflinePack,
        onTranslate = viewModel::translateNow,
        onSpeakNormal = { viewModel.speakTargetResult(slow = false) },
        onSpeakSlow = { viewModel.speakTargetResult(slow = true) },
        onSaveToDeck = viewModel::saveToPracticeDeck
    )
}

@Composable
fun GoogleTranslateScreen(
    state: GoogleTranslateUiState,
    onInputChange: (String) -> Unit,
    onSwapDirection: () -> Unit,
    onDownloadPack: () -> Unit,
    onTranslate: () -> Unit,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onSaveToDeck: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Βιβλιοθήκη Γλώσσας Google (ML Kit Offline)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val langCode = state.activeLanguage.mlKitCode.uppercase()
                val statusText = when (val s = state.modelStatus) {
                    ModelDownloadStatus.Checking -> "Έλεγχος πακέτου Google (EL↔$langCode)…"
                    ModelDownloadStatus.NotDownloaded -> "Το offline πακέτο Google (EL↔$langCode) δεν έχει κατέβει ακόμα."
                    ModelDownloadStatus.Downloading -> "Λήψη πακέτου Google (EL↔$langCode) στη συσκευή…"
                    ModelDownloadStatus.ReadyOffline -> "Έτοιμο για χρήση Offline (Google ML Kit EL↔$langCode)"
                    is ModelDownloadStatus.Error -> s.message
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                if (state.modelStatus is ModelDownloadStatus.NotDownloaded ||
                    state.modelStatus is ModelDownloadStatus.Error
                ) {
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton(onClick = onDownloadPack) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = "Λήψη")
                        Spacer(Modifier.width(6.dp))
                        Text("Λήψη")
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onSwapDirection,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Icon(Icons.Rounded.SwapHoriz, contentDescription = "Αλλαγή κατεύθυνσης")
            Spacer(Modifier.width(8.dp))
            Text(state.direction.labelFor(state.activeLanguage))
        }

        OutlinedTextField(
            value = state.inputText,
            onValueChange = onInputChange,
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            placeholder = {
                Text(
                    if (state.direction == TranslationDirection.GREEK_TO_TARGET) {
                        "Γράψε οποιαδήποτε φράση στα Ελληνικά…"
                    } else {
                        "Γράψε οποιαδήποτε φράση στα ${state.activeLanguage.shortLabel}…"
                    }
                )
            },
            shape = RoundedCornerShape(18.dp)
        )

        Button(
            onClick = onTranslate,
            enabled = state.inputText.isNotBlank() && !state.isTranslating,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
        ) {
            if (state.isTranslating) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            } else {
                Icon(Icons.Rounded.Translate, contentDescription = "Μετάφραση")
                Spacer(Modifier.width(8.dp))
                Text("Μετάφραση με Google")
            }
        }

        state.errorMessage?.let { err ->
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (state.translatedText.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Αποτέλεσμα:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = state.translatedText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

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
                            Text("Άκουσε ${state.activeLanguage.bcp47Tag}")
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

                    Button(
                        onClick = onSaveToDeck,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Αποθήκευση")
                        Spacer(Modifier.width(8.dp))
                        Text("Αποθήκευση στις «Δικές μου»")
                    }

                    state.savedConfirmation?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
