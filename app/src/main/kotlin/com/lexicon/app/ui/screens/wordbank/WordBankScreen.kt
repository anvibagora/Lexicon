package com.lexicon.app.ui.screens.wordbank

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import com.lexicon.app.data.repository.toDomain
import com.lexicon.app.ui.components.CARD_COLORS
import com.lexicon.app.ui.components.SectionLabel
import com.lexicon.app.ui.components.WordBankCard
import com.lexicon.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun WordBankScreen(
    repository: com.lexicon.app.data.repository.LexiconRepository,
    navController: NavController
) {
    val context = LocalContext.current
    val vm: WordBankViewModel = viewModel(factory = WordBankViewModel.factory(context))
    val kb = LocalSoftwareKeyboardController.current

    val store by vm.store.collectAsState()
    val searchInput by vm.searchInput.collectAsState()
    val lookupResult by vm.lookupResult.collectAsState()
    val lookupLoading by vm.lookupLoading.collectAsState()
    val lookupError by vm.lookupError.collectAsState()
    val addedConfirmation by vm.addedConfirmation.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // ── Header ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Word Bank",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = Ink
            )
            // Add word button (ember pill)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Ember)
                    .clickable { /* scroll to add section */ }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Cream, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add word", color = Cream, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Saved Words ───────────────────────────────────────────────────────
        if (store.wordBank.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Sage.copy(alpha = 0.3f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Your Word Bank is empty.\nAdd words below to build your personal vocabulary!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            store.wordBank.forEachIndexed { idx, stored ->
                WordBankCard(
                    word = stored.word,
                    ipa = stored.ipa,
                    partOfSpeech = stored.partOfSpeech,
                    definition = stored.definition,
                    pointsEarned = stored.pointsEarned.coerceAtLeast(10),
                    colorIndex = idx,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = { vm.removeWord(stored.word) }
                        )
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Add a Word Section ────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, Sage, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column {
                SectionLabel("ADD A WORD OR PHRASE")
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Type here and we'll fetch IPA, type, definition and an example.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkLight
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { vm.setSearchInput(it) },
                    placeholder = { Text("e.g. mellifluous", color = InkLight.copy(alpha = 0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    trailingIcon = {
                        if (searchInput.isNotBlank()) {
                            IconButton(onClick = {
                                kb?.hide()
                                vm.lookupWord()
                            }) {
                                Icon(Icons.Filled.Search, contentDescription = "Look up", tint = Olive)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Ember,
                        unfocusedBorderColor = Sage,
                        focusedContainerColor = Cream,
                        unfocusedContainerColor = Cream
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(onSearch = {
                        kb?.hide()
                        vm.lookupWord()
                    })
                )

                // Loading
                if (lookupLoading) {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Ember,
                        trackColor = Sage.copy(alpha = 0.3f)
                    )
                }

                // Error
                lookupError?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, color = Coral, style = MaterialTheme.typography.bodySmall)
                }

                // Lookup result preview
                AnimatedVisibility(visible = lookupResult != null, enter = fadeIn(), exit = fadeOut()) {
                    lookupResult?.let { entry ->
                        Column {
                            Spacer(Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Olive)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = entry.word.replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Cream,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "${entry.ipa} · ${entry.partOfSpeech}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Sage
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = entry.definition,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Cream
                                    )
                                    if (entry.example.isNotBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "\"${entry.example}\"",
                                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                            color = Sage
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Earns +10 pts when added",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkLight
                                )
                                Button(
                                    onClick = { vm.addLookupToWordBank() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Ember),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Save to Word Bank", color = Cream, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Confirmation
                addedConfirmation?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "✅ \"${it.replaceFirstChar { c -> c.uppercase() }}\" saved to your Word Bank! Use it in sentences to earn bonus points.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Olive,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
