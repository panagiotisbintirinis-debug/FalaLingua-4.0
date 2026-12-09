package com.falalingua.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.falalingua.app.data.session.LanguageSessionManager
import com.falalingua.app.domain.model.TargetLanguage
import com.falalingua.app.ui.components.LanguageSelectorBar
import com.falalingua.app.ui.dialogue.DialogueRoute
import com.falalingua.app.ui.dictionary.DictionaryRoute
import com.falalingua.app.ui.foundations.FoundationStage
import com.falalingua.app.ui.foundations.FoundationsRoute
import com.falalingua.app.ui.guide.ProgressAndGuideRoute
import com.falalingua.app.ui.home.HomeDashboardRoute
import com.falalingua.app.ui.practice.PracticeRoute
import com.falalingua.app.ui.quiz.ListeningQuizRoute
import com.falalingua.app.ui.stories.StoriesRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class MainShellViewModel @Inject constructor(
    private val sessionManager: LanguageSessionManager
) : ViewModel() {
    val selectedLanguage: StateFlow<TargetLanguage> = sessionManager.selectedLanguage
    val dailyStreak: StateFlow<Int> = sessionManager.dailyStreak
    fun selectLanguage(language: TargetLanguage) = sessionManager.selectLanguage(language)
}

@Composable
fun MainAppScaffold(
    shellViewModel: MainShellViewModel = hiltViewModel()
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var learnSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Βάσεις (Αλφάβητο/Λέξεις/Ορθογραφία), 1 = Προτάσεις, 2 = Διάλογοι
    var requestedStageOrdinal by rememberSaveable { mutableIntStateOf(0) }
    var showGuideOverlay by rememberSaveable { mutableStateOf(false) }

    val activeLanguage by shellViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val dailyStreak by shellViewModel.dailyStreak.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 0,
                    onClick = { showGuideOverlay = false; selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = "Αρχή") },
                    label = { Text("Αρχή") }
                )
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 1,
                    onClick = { showGuideOverlay = false; selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.School, contentDescription = "Μάθημα") },
                    label = { Text("Μάθημα") }
                )
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 2,
                    onClick = { showGuideOverlay = false; selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.MenuBook, contentDescription = "Λεξικό") },
                    label = { Text("Λεξικό") }
                )
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 3,
                    onClick = { showGuideOverlay = false; selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Headphones, contentDescription = "Κουίζ") },
                    label = { Text("Κουίζ") }
                )
                NavigationBarItem(
                    selected = !showGuideOverlay && selectedTab == 4,
                    onClick = { showGuideOverlay = false; selectedTab = 4 },
                    icon = { Icon(Icons.Rounded.AutoStories, contentDescription = "Ιστορίες") },
                    label = { Text("Ιστορίες") }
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
                dailyStreak = dailyStreak,
                isGuideOpen = showGuideOverlay,
                onSelectLanguage = shellViewModel::selectLanguage,
                onToggleGuide = { showGuideOverlay = !showGuideOverlay }
            )

            if (showGuideOverlay) {
                ProgressAndGuideRoute()
            } else {
                when (selectedTab) {
                    0 -> HomeDashboardRoute(
                        onOpenFoundationStage = { stage ->
                            requestedStageOrdinal = stage.ordinal
                            learnSubTab = 0
                            selectedTab = 1
                        },
                        onOpenStories = { selectedTab = 4 },
                        onOpenDictionary = { selectedTab = 2 }
                    )
                    1 -> {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = learnSubTab == 0,
                                    onClick = { learnSubTab = 0 },
                                    label = { Text("Από το Μηδέν") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = learnSubTab == 1,
                                    onClick = { learnSubTab = 1 },
                                    label = { Text("Προτάσεις & SRS") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = learnSubTab == 2,
                                    onClick = { learnSubTab = 2 },
                                    label = { Text("Διάλογοι") }
                                )
                            }
                        }
                        when (learnSubTab) {
                            0 -> FoundationsRoute(
                                initialStage = FoundationStage.entries.getOrElse(requestedStageOrdinal) {
                                    FoundationStage.ALPHABET
                                }
                            )
                            1 -> PracticeRoute()
                            else -> DialogueRoute()
                        }
                    }
                    2 -> DictionaryRoute()
                    3 -> ListeningQuizRoute()
                    4 -> StoriesRoute()
                }
            }
        }
    }
}
