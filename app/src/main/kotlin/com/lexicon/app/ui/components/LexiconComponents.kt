package com.lexicon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lexicon.app.ui.theme.*

/**
 * The big WOTD hero card — olive background, full-width rounded card.
 */
@Composable
fun WotdCard(
    word: String,
    ipa: String,
    phoneticGuide: String,
    partOfSpeech: String,
    definition: String,
    example: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Olive)
            .padding(24.dp)
    ) {
        Column {
            Text(
                text = "WORD OF THE DAY",
                style = MaterialTheme.typography.labelSmall,
                color = Sage,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = word.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.displayMedium,
                color = Cream,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$partOfSpeech · $ipa · $phoneticGuide",
                style = MaterialTheme.typography.bodySmall,
                color = Sage
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = definition,
                style = MaterialTheme.typography.bodyMedium,
                color = Cream
            )
            if (example.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "\"$example\"",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = Sage
                )
            }
        }
    }
}

/**
 * Colourful word card used in the Word Bank list.
 * Each word gets a colour from the Lexicon palette round-robin.
 */
val CARD_COLORS = listOf(Coral, Sage, Sky, Lilac, Ember)

@Composable
fun WordBankCard(
    word: String,
    ipa: String,
    partOfSpeech: String,
    definition: String,
    userSentence: String = "",
    pointsEarned: Int,
    colorIndex: Int,
    modifier: Modifier = Modifier
) {
    val bg = CARD_COLORS[colorIndex % CARD_COLORS.size]
    val textColor = if (bg == Sage || bg == Sky || bg == Lilac) Ink else Cream

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = word.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.headlineLarge,
                    color = textColor,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "+$pointsEarned PTS",
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$ipa · $partOfSpeech",
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.75f)
            )
            if (definition.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = definition,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.85f),
                    maxLines = 2
                )
            }
            if (userSentence.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Cream.copy(alpha = 0.25f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Your sentence: $userSentence",
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor
                    )
                }
            }
        }
    }
}

/**
 * Section label chip (e.g. "WORD OF THE DAY", "TODAY'S SENTENCE")
 */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.5.sp,
        modifier = modifier
    )
}

/**
 * Medal badge circle
 */
@Composable
fun MedalCircle(color: Color, earned: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(50))
            .background(if (earned) color else Color(0xFFD9CFC5))
    )
}

/**
 * Points chip — dark pill with pts
 */
@Composable
fun PointsChip(points: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Ink)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = "$points pts",
            style = MaterialTheme.typography.labelLarge,
            color = Cream,
            fontWeight = FontWeight.Bold
        )
    }
}
