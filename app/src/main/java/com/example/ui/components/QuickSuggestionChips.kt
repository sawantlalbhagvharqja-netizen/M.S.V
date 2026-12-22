package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remote.ScienceExhibitionCatalog
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.TextPrimary

@Composable
fun QuickSuggestionChips(
    onSuggestionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ScienceExhibitionCatalog.suggestedQuestions) { suggestion ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateContainer)
                    .clickable {
                        // Strip leading emoji if present for sending clean query or full string
                        val queryText = suggestion.replace(Regex("^[^\b\\w]+"), "").trim()
                        onSuggestionSelected(queryText)
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("suggestion_chip_$suggestion")
            ) {
                Text(
                    text = suggestion,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                )
            }
        }
    }
}
