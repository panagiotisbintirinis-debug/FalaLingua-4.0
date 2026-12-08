package com.falalingua.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
    isGuideOpen: Boolean,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onToggleGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TargetLanguage.entries.forEach { lang ->
            FilterChip(
                selected = selectedLanguage == lang,
                onClick = { onSelectLanguage(lang) },
                label = {
                    Text(
                        text = "${lang.flagEmoji} ${lang.shortLabel}",
                        fontWeight = if (selectedLanguage == lang) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }
        IconButton(onClick = onToggleGuide) {
            Icon(
                imageVector = Icons.Rounded.Insights,
                contentDescription = "Πρόοδος & Οδηγός Προφοράς",
                tint = if (isGuideOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
