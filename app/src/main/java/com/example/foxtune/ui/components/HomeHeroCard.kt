package com.example.foxtune.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.foxtune.ui.theme.FoxOrange
import com.example.foxtune.ui.theme.TextSecondary

@Composable
fun HomeHeroCard(
    modifier: Modifier = Modifier,
) {
    val quote = remember { musicQuotes.random() }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(0.dp),
        shadowElevation = 14.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "\"${quote.text}\"",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.94f),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = quote.author,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "FoxTune",
                style = MaterialTheme.typography.labelSmall,
                color = FoxOrange.copy(alpha = 0.82f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

private data class MusicQuote(
    val text: String,
    val author: String,
)

private val musicQuotes =
    listOf(
        MusicQuote(
            text = "Where words fail,\nmusic speaks.",
            author = "Hans Christian Andersen",
        ),
        MusicQuote(
            text = "Music gives a soul to the universe.",
            author = "Plato",
        ),
        MusicQuote(
            text = "Virtually every writer I know would rather be a musician.",
            author = "Kurt Vonnegut",
        ),
        MusicQuote(
            text = "After silence, music comes nearest to the inexpressible.",
            author = "Aldous Huxley",
        ),
        MusicQuote(
            text = "Music is the universal language of mankind.",
            author = "Henry Wadsworth Longfellow",
        ),
    )
