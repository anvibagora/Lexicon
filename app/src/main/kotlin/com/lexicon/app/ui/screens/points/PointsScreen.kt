package com.lexicon.app.ui.screens.points

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lexicon.app.data.model.*
import com.lexicon.app.ui.components.MedalCircle
import com.lexicon.app.ui.components.SectionLabel
import com.lexicon.app.ui.theme.*

@Composable
fun PointsScreen(
    repository: com.lexicon.app.data.repository.LexiconRepository,
    navController: NavController
) {
    val context = LocalContext.current
    val vm: PointsViewModel = viewModel(factory = PointsViewModel.factory(context))
    val store by vm.store.collectAsState()

    val totalPts = store.totalPoints
    val medal = medalForPoints(totalPts)
    val nextMedal = medal.next()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            text = "Points",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Black,
            color = Ink
        )

        Spacer(Modifier.height(16.dp))

        // ── Progress Card ─────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Olive)
                .padding(24.dp)
        ) {
            Column {
                nextMedal?.let {
                    Text(
                        text = "NEXT MEDAL · ${it.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Sage,
                        letterSpacing = 1.sp
                    )
                } ?: Text(
                    text = "🏆 MAXIMUM MEDAL ACHIEVED!",
                    style = MaterialTheme.typography.labelSmall,
                    color = MedalGold,
                    letterSpacing = 1.sp
                )

                Spacer(Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$totalPts",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Black,
                        color = Cream
                    )
                    if (nextMedal != null) {
                        Text(
                            text = " /${nextMedal.threshold}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Sage,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Progress bar
                if (nextMedal != null) {
                    val prevThreshold = medal.threshold.toFloat()
                    val nextThreshold = nextMedal.threshold.toFloat()
                    val progress = ((totalPts - prevThreshold) / (nextThreshold - prevThreshold)).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Coral,
                        trackColor = Sage.copy(alpha = 0.3f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${nextMedal.threshold - totalPts} pts to ${nextMedal.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Sage
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Recent Points ─────────────────────────────────────────────────────
        if (store.pointEvents.isNotEmpty()) {
            SectionLabel("RECENT POINTS")
            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.6f))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    store.pointEvents.take(8).forEach { ev ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = ev.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "+${ev.points}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Olive
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // ── Medals / Rewards ──────────────────────────────────────────────────
        SectionLabel("REWARDS")
        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Lilac.copy(alpha = 0.4f))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val medalColors = listOf(MedalBronze, MedalSilver, MedalGold, MedalPlatinum)
                    Medal.entries.forEachIndexed { idx, m ->
                        val earned = totalPts >= m.threshold
                        MedalCircle(
                            color = medalColors[idx],
                            earned = earned
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                val earnedMedals = Medal.entries.filter { totalPts >= it.threshold }
                val unearnedMedals = Medal.entries.filter { totalPts < it.threshold }
                if (earnedMedals.isNotEmpty()) {
                    Text(
                        text = "${earnedMedals.last().label} unlocked · ${unearnedMedals.joinToString(", ") { it.label.split(" ").last() }} to go",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink
                    )
                } else {
                    Text(
                        text = "Earn ${Medal.BRONZE.threshold} pts to unlock your first medal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Score Higher Tip ──────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Coral.copy(alpha = 0.85f))
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "SCORE HIGHER",
                    style = MaterialTheme.typography.labelSmall,
                    color = Cream,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Weave in past words, vary sentence structure, choose precise verbs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Cream
                )
            }
        }

        // ── Streak ────────────────────────────────────────────────────────────
        if (store.streakDays > 0) {
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Sky)
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "STREAK",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${store.streakDays} days",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = Ink
                    )
                    Text(
                        text = "Rounded chips, big numbers, tiny labels.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
