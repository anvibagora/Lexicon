package com.lexicon.app.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lexicon.app.data.model.medalForPoints
import com.lexicon.app.ui.components.*
import com.lexicon.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: com.lexicon.app.data.repository.LexiconRepository,
    navController: NavController
) {
    val context = LocalContext.current
    val vm: HomeViewModel = viewModel(factory = HomeViewModel.factory(context))

    val wotdEntry by vm.wotdEntry.collectAsState()
    val wotdLoading by vm.wotdLoading.collectAsState()
    val wotdError by vm.wotdError.collectAsState()
    val sentenceInput by vm.sentenceInput.collectAsState()
    val gradeResult by vm.gradeResult.collectAsState()
    val challengeSubmitted by vm.challengeSubmitted.collectAsState()
    val store by vm.store.collectAsState()
    val showMySpace by vm.showMySpace.collectAsState()
    val showPrompt by vm.showPrompt.collectAsState()
    val mySpaceInput by vm.mySpaceInput.collectAsState()
    val mySpaceTitle by vm.mySpaceTitle.collectAsState()
    val mySpaceGrade by vm.mySpaceGrade.collectAsState()
    val promptText by vm.promptText.collectAsState()
    val promptGrade by vm.promptGrade.collectAsState()
    val currentPrompt by vm.currentPrompt.collectAsState()
    val kb = LocalSoftwareKeyboardController.current

    val medal = medalForPoints(store.totalPoints)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // ── Header ──────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = store.username,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Ink
                )
                Text(
                    text = "${medal.label.split(" ").first()} · ${medal.label.split(" ").last()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkLight
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Streak chip
                if (store.streakDays > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Sky)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "🔥 ${store.streakDays}d",
                            style = MaterialTheme.typography.labelLarge,
                            color = Ink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                PointsChip(store.totalPoints)
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── WOTD Card ────────────────────────────────────────────────────────
        when {
            wotdLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Olive),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Sage)
                }
            }
            wotdError != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Olive)
                        .padding(24.dp)
                ) {
                    Column {
                        Text(wotdError!!, color = Cream, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { vm.loadWotd() },
                            colors = ButtonDefaults.buttonColors(containerColor = Coral)
                        ) { Text("Retry") }
                    }
                }
            }
            wotdEntry != null -> {
                WotdCard(
                    word = wotdEntry!!.word,
                    ipa = wotdEntry!!.ipa,
                    phoneticGuide = wotdEntry!!.phoneticGuide,
                    partOfSpeech = wotdEntry!!.partOfSpeech,
                    definition = wotdEntry!!.definition,
                    example = wotdEntry!!.example
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Daily Sentence Challenge ──────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Sage.copy(alpha = 0.35f))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionLabel("TODAY'S SENTENCE")
                    Text(
                        text = "+50 PTS",
                        style = MaterialTheme.typography.labelLarge,
                        color = Olive,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))

                if (challengeSubmitted && gradeResult == null) {
                    // Already done today
                    Text(
                        text = "✅ Challenge complete for today!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Olive,
                        fontWeight = FontWeight.SemiBold
                    )
                } else if (gradeResult != null) {
                    GradeResultCard(result = gradeResult!!, accentColor = Sage)
                } else {
                    OutlinedTextField(
                        value = sentenceInput,
                        onValueChange = { vm.setSentenceInput(it) },
                        placeholder = {
                            Text(
                                text = "Write a sentence using \"${wotdEntry?.word ?: "today's word"}\"…",
                                color = InkLight.copy(alpha = 0.6f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Olive,
                            unfocusedBorderColor = Sage,
                            focusedContainerColor = Cream,
                            unfocusedContainerColor = Cream
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            kb?.hide()
                            vm.submitSentenceChallenge()
                        }),
                        minLines = 2
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            kb?.hide()
                            vm.submitSentenceChallenge()
                        },
                        modifier = Modifier.align(Alignment.End),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Submit", color = Cream, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── My Space + Prompt Writing quick tiles ─────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickTile(
                title = "My Space",
                subtitle = "${store.freeformLogs.size} entries · Create",
                backgroundColor = Coral,
                modifier = Modifier.weight(1f),
                onClick = { vm.toggleMySpace() }
            )
            QuickTile(
                title = "Prompt Writing",
                subtitle = "New prompt ready",
                backgroundColor = Lilac,
                modifier = Modifier.weight(1f),
                onClick = { vm.togglePrompt() }
            )
        }

        // ── My Space Panel ────────────────────────────────────────────────────
        AnimatedVisibility(visible = showMySpace) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    "My Space — Freeform Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Ink
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = mySpaceTitle,
                    onValueChange = { vm.setMySpaceTitle(it) },
                    label = { Text("Title (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Coral, unfocusedBorderColor = Sage,
                        focusedContainerColor = Cream, unfocusedContainerColor = Cream
                    )
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = mySpaceInput,
                    onValueChange = { vm.setMySpaceInput(it) },
                    label = { Text("Write your story, speech, or notes…") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Coral, unfocusedBorderColor = Sage,
                        focusedContainerColor = Cream, unfocusedContainerColor = Cream
                    )
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { kb?.hide(); vm.submitMySpace() },
                    colors = ButtonDefaults.buttonColors(containerColor = Coral),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.End)
                ) { Text("Submit for Grading", color = Cream, fontWeight = FontWeight.Bold) }

                mySpaceGrade?.let {
                    Spacer(Modifier.height(12.dp))
                    GradeResultCard(result = it, accentColor = Coral)
                }

                // Recent logs preview
                if (store.freeformLogs.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("Recent Entries", style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold)
                    store.freeformLogs.take(3).forEach { log ->
                        Spacer(Modifier.height(8.dp))
                        LogEntryCard(log = log)
                    }
                }
            }
        }

        // ── Prompt Writing Panel ──────────────────────────────────────────────
        AnimatedVisibility(visible = showPrompt) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Prompt Writing",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Ink
                    )
                    IconButton(onClick = { vm.refreshPrompt() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "New prompt", tint = Ink)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Lilac)
                        .padding(16.dp)
                ) {
                    Text(
                        text = currentPrompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { vm.setPromptText(it) },
                    label = { Text("Your response…") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Lilac, unfocusedBorderColor = Sage,
                        focusedContainerColor = Cream, unfocusedContainerColor = Cream
                    )
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { kb?.hide(); vm.submitPrompt() },
                    colors = ButtonDefaults.buttonColors(containerColor = Lilac),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.End)
                ) { Text("Submit", color = Ink, fontWeight = FontWeight.Bold) }

                promptGrade?.let {
                    Spacer(Modifier.height(12.dp))
                    GradeResultCard(result = it, accentColor = Lilac)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ─── Shared sub-composables ────────────────────────────────────────────────────

@Composable
fun QuickTile(
    title: String,
    subtitle: String,
    backgroundColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val textColor = if (backgroundColor == com.lexicon.app.ui.theme.Lilac) Ink else Cream
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(18.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun GradeResultCard(
    result: com.lexicon.app.data.model.GradeResult,
    accentColor: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(accentColor.copy(alpha = 0.18f))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Score: ${result.totalPoints} pts",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Ink
                )
            }
            Spacer(Modifier.height(8.dp))
            result.breakdown.forEach { (k, v) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(k, style = MaterialTheme.typography.bodySmall, color = InkLight)
                    Text("+$v", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Ink)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = result.feedback,
                style = MaterialTheme.typography.bodySmall,
                color = Ink,
                lineHeight = 18.sp
            )
            result.correctedVersion?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "✏️ Elevated: $it",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = InkLight
                )
            }
        }
    }
}

@Composable
fun LogEntryCard(log: com.lexicon.app.data.repository.FreeformLog) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(InkLight.copy(alpha = 0.08f))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(log.title, style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold)
                Text("+${log.totalPoints} pts", style = MaterialTheme.typography.labelLarge, color = Olive)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                log.originalText.take(80) + if (log.originalText.length > 80) "…" else "",
                style = MaterialTheme.typography.bodySmall,
                color = InkLight
            )
        }
    }
}
