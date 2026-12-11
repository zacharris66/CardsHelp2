package com.zacharris.cardshelp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zacharris.cardshelp.cardLogic.evaluate
import com.zacharris.cardshelp.data.PreviousHands
import com.zacharris.cardshelp.viewModels.viewPastHandsViewModel
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBack) {
                Text("Back")
            }

            Text(
                text = "Past Hands",
                modifier = Modifier.padding(start = 12.dp),
                style = MaterialTheme.typography.titleLarge
            )
        }

        // pick which game to show
        var showGameMenu by remember { mutableStateOf(false) }
        val selectedGame = viewModel.sessions.find { it.id == viewModel.selectedSessionId }

        Box(modifier = Modifier.padding(top = 8.dp)) {
            OutlinedButton(onClick = { showGameMenu = true }) {
                Text(selectedGame?.let { "Game ${it.id}" } ?: "All games")
            }
            DropdownMenu(
                expanded = showGameMenu,
                onDismissRequest = { showGameMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("All games") },
                    onClick = {
                        showGameMenu = false
                        viewModel.selectSession(null)
                    }
                )
                viewModel.sessions.forEach { session ->
                    DropdownMenuItem(
                        text = {
                            Text("Game ${session.id} · " +
                                    session.startedAt.substringBefore('.').replace('T', ' '))
                        },
                        onClick = {
                            showGameMenu = false
                            viewModel.selectSession(session.id)
                        }
                    )
                }
            }
        }

        Text(
            text = "${hands.size} saved hands",
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (hands.isEmpty()) {
            Text("No saved hands yet")
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(hands.sortedByDescending { it.name }) { hand ->
                    PastHand(hand)
                }
            }
        }
    }
}

@Composable
fun PastHand(
    hand: PreviousHands,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = "Saved Hand",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = hand.name.substringBefore('.').replace('T', ' ')
            )

            Text(
                text = "Cards (${hand.cardsInHand.size}):",
                modifier = Modifier.padding(top = 8.dp)
            )

            if (hand.cardsInHand.isEmpty()) {
                Text("No cards recorded")
            } else {
                Text(
                    text = hand.cardsInHand.joinToString(" | ") { card ->
                        "${card.value} of ${card.suit}"
                    }
                )
            }
            val handType = try {
                evaluate(hand.cardsInHand).name.replace("_", " ")
            } catch (e: IllegalArgumentException) {
                "Unknown Hand"
            }

            Text(
                text = "Hand: $handType",
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = "Rank: ${hand.rankStatus ?: "Not evaluated"}",
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
