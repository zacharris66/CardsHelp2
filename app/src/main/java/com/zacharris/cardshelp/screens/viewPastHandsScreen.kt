package com.zacharris.cardshelp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zacharris.cardshelp.cardLogic.evaluate
import com.zacharris.cardshelp.data.GameSession
import com.zacharris.cardshelp.data.PreviousHands
import com.zacharris.cardshelp.ui.components.AppTopBar
import com.zacharris.cardshelp.ui.components.FeltStripBrush
import com.zacharris.cardshelp.ui.components.PlayingCard
import com.zacharris.cardshelp.ui.components.formatTimestamp
import com.zacharris.cardshelp.ui.theme.Gold
import com.zacharris.cardshelp.ui.theme.MutedGrey
import com.zacharris.cardshelp.ui.theme.OffWhite
import com.zacharris.cardshelp.ui.theme.WineRed
import com.zacharris.cardshelp.viewModels.viewPastHandsViewModel

@Composable
fun ViewPastHandsScreen(
    modifier: Modifier = Modifier,
    viewModel: viewPastHandsViewModel,
    onBack: () -> Unit
) {
    val hands by viewModel.hands

    LaunchedEffect(Unit) {
        viewModel.refreshHands(selectLatest = true)
    }

    val selectedGame = viewModel.sessions.find { it.id == viewModel.selectedSessionId }
    val countText = if (hands.size == 1) "1 hand" else "${hands.size} hands"

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = "Past Hands",
            subtitle = countText,
            navigation = {
                TextButton(onClick = onBack) {
                    Text("‹ Back", color = OffWhite)
                }
            },
            actions = {
                GameFilter(
                    sessions = viewModel.sessions,
                    selectedGame = selectedGame,
                    onSelect = { id -> viewModel.selectSession(id) }
                )
            }
        )

        if (hands.isEmpty()) {
            // empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No hands yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (selectedGame != null)
                            "Hands you evaluate in Game ${selectedGame.id} will show up here."
                        else
                            "Hands you evaluate will show up here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGrey,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(hands.sortedByDescending { it.name }, key = { it.name }) { hand ->
                    // when showing all games, also say which game each hand was in
                    PastHandItem(hand = hand, showGame = selectedGame == null)
                }
            }
        }
    }
}

// gold "Game 3 ▾" button that picks which game to show
@Composable
private fun GameFilter(
    sessions: List<GameSession>,
    selectedGame: GameSession?,
    onSelect: (Long?) -> Unit
) {
    var open by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { open = true },
            border = BorderStroke(1.dp, Gold.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text((selectedGame?.let { "Game ${it.id}" } ?: "All games") + " ▾")
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false }
        ) {
            DropdownMenuItem(
                text = { Text("All games") },
                onClick = {
                    open = false
                    onSelect(null)
                }
            )
            sessions.forEach { session ->
                DropdownMenuItem(
                    text = { Text("Game ${session.id} · ${formatTimestamp(session.startedAt)}") },
                    onClick = {
                        open = false
                        onSelect(session.id)
                    }
                )
            }
        }
    }
}

// one saved hand: name + rank badge, the 5 cards on a felt strip, and the time
@Composable
private fun PastHandItem(
    hand: PreviousHands,
    showGame: Boolean
) {
    val handType = runCatching { evaluate(hand.cardsInHand) }.getOrNull()
    val rank = handType?.rank ?: hand.rankStatus

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = handType?.displayName ?: "Unknown hand",
                    style = MaterialTheme.typography.titleMedium,
                    color = Gold,
                    modifier = Modifier.weight(1f)
                )
                if (rank != null) {
                    Text(
                        text = "$rank / 10",
                        style = MaterialTheme.typography.labelLarge,
                        color = OffWhite,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(WineRed)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FeltStripBrush)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                hand.cardsInHand.forEach { card ->
                    PlayingCard(card = card, width = 44.dp)
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = formatTimestamp(hand.name) + if (showGame) " · Game ${hand.sessionId}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGrey
            )
        }
    }
}
