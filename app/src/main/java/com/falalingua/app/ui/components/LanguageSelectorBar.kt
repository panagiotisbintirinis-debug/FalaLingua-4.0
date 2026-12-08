package com.falalingua.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.falalingua.app.domain.model.TargetLanguage

@Composable
fun LanguageSelectorBar(
    selectedLanguage: TargetLanguage,
    onSelectLanguage: (TargetLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TargetLanguage.entries.forEach { lang ->
            FilterChip(
                selected = selectedLanguage == lang,
                onClick = { onSelectLanguage(lang) },
                label = {
                    Text(
                        text = "${lang.flagEmoji} ${lang.shortLabel} (${lang.bcp47Tag})",
                        fontWeight = if (selectedLanguage == lang) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }
    }
}
