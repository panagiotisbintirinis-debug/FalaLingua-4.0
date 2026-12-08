package com.falalingua.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.ui.components.LanguageSelectorBar
import com.falalingua.app.ui.dialogue.DialogueRoute
import com.falalingua.app.ui.guide.ProgressAndGuideRoute
import com.falalingua.app.ui.practice.PracticeRoute
import com.falalingua.app.ui.quiz.ListeningQuizRoute
import com.falalingua.app.ui.translate.GoogleTranslateRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class MainShellViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager
) : ViewModel() {
    val selectedLanguage: StateFlow<TargetLanguage> = sessionManager.selectedLanguage
    fun selectLanguage(language: TargetLanguage) = sessionManager.selectLanguage(language)
}

@Composable
fun MainAppScaffold(
    shellViewModel: MainShellViewModel = hiltViewModel()
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val activeLanguage by shellViewModel.selectedLanguage.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "Εξάσκηση") },
                    label = { Text("Εξάσκηση") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Forum, contentDescription = "Διάλογος") },
                    label = { Text("Διάλογος") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Headphones, contentDescription = "Ακουστικό Κουίζ") },
                    label = { Text("Κουίζ") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Translate, contentDescription = "Μετάφραση Google") },
                    label = { Text("Google") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Rounded.Insights, contentDescription = "Οδηγός & Στατιστικά") },
                    label = { Text("Οδηγός") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Μόνιμη μπάρα επιλογής γλώσσας (🇵🇹 pt-PT / 🇫🇷 fr-FR)
            LanguageSelectorBar(
                selectedLanguage = activeLanguage,
                onSelectLanguage = shellViewModel::selectLanguage
            )

            when (selectedTab) {
                0 -> PracticeRoute()
                1 -> DialogueRoute()
                2 -> ListeningQuizRoute()
                3 -> GoogleTranslateRoute()
                4 -> ProgressAndGuideRoute()
            }
        }
    }
}
