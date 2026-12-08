package com.falalingua.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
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
import androidx.compose.runtime.mutableStateOf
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
import com.falalingua.app.ui.stories.StoriesRoute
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
    var showGuideOverlay by rememberSaveable { mutableStateOf(false) }
    val activeLanguage by shellViewModel.selectedLanguage.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 0,
                    onClick = { showGuideOverlay = false; selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "Εξάσκηση") },
                    label = { Text("Εξάσκηση") }
                )
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 1,
                    onClick = { showGuideOverlay = false; selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Forum, contentDescription = "Διάλογος") },
                    label = { Text("Διάλογος") }
                )
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 2,
                    onClick = { showGuideOverlay = false; selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Headphones, contentDescription = "Κουίζ") },
                    label = { Text("Κουίζ") }
                )
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 3,
                    onClick = { showGuideOverlay = false; selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.AutoStories, contentDescription = "Ιστορίες") },
                    label = { Text("Ιστορίες") }
                )
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 4,
                    onClick = { showGuideOverlay = false; selectedTab = 4 },
                    icon = { Icon(Icons.Rounded.Translate, contentDescription = "Google") },
                    label = { Text("Google") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LanguageSelectorBar(
                selectedLanguage = activeLanguage,
                isGuideOpen = showGuideOverlay,
                onSelectLanguage = shellViewModel::selectLanguage,
                onToggleGuide = { showGuideOverlay = !showGuideOverlay }
            )

            if (showGuideOverlay) {
                ProgressAndGuideRoute()
            } else {
                when (selectedTab) {
                    0 -> PracticeRoute()
                    1 -> DialogueRoute()
                    2 -> ListeningQuizRoute()
                    3 -> StoriesRoute()
                    4 -> GoogleTranslateRoute()
                }
            }
        }
    }
}
