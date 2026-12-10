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
import com.falalingua.app.ui.course.CoursePathRoute
import com.falalingua.app.ui.dialogue.DialogueRoute
import com.falalingua.app.ui.guide.ProgressAndGuideRoute
import com.falalingua.app.ui.review.ReviewAndBankRoute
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
    var immersionSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Ιστορίες, 1 = Διάλογοι
    var showSettingsAndGuide by rememberSaveable { mutableStateOf(false) }

    val activeLanguage by shellViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val dailyStreak by shellViewModel.dailyStreak.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !showSettingsAndGuide && selectedTab == 0,
                    onClick = { showSettingsAndGuide = false; selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.School, contentDescription = "Μονοπάτι") },
                    label = { Text("Μονοπάτι") }
                )
                NavigationBarItem(
                    selected = !showSettingsAndGuide && selectedTab == 1,
                    onClick = { showSettingsAndGuide = false; selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.MenuBook, contentDescription = "Επανάληψη & Λεξικό") },
                    label = { Text("Επανάληψη & Word-Bank") }
                )
                NavigationBarItem(
                    selected = !showSettingsAndGuide && selectedTab == 2,
                    onClick = { showSettingsAndGuide = false; selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.AutoStories, contentDescription = "Ιστορίες & Διάλογοι") },
                    label = { Text("Ιστορίες & Διάλογοι") }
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
                isSettingsOpen = showSettingsAndGuide,
                onSelectLanguage = shellViewModel::selectLanguage,
                onToggleSettings = { showSettingsAndGuide = !showSettingsAndGuide }
            )

            if (showSettingsAndGuide) {
                ProgressAndGuideRoute()
            } else {
                when (selectedTab) {
                    0 -> CoursePathRoute()
                    1 -> ReviewAndBankRoute()
                    else -> {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = immersionSubTab == 0,
                                    onClick = { immersionSubTab = 0 },
                                    label = { Text("Κλιμακωτές Ιστορίες") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = immersionSubTab == 1,
                                    onClick = { immersionSubTab = 1 },
                                    label = { Text("Φωνητικοί Διάλογοι") }
                                )
                            }
                        }
                        if (immersionSubTab == 0) {
                            StoriesRoute()
                        } else {
                            DialogueRoute()
                        }
                    }
                }
            }
        }
    }
}
