package com.zacharris.cardshelp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zacharris.cardshelp.data.Card
import com.zacharris.cardshelp.data.Suit
import com.zacharris.cardshelp.data.Value
import com.zacharris.cardshelp.ui.theme.CharcoalHigh
import com.zacharris.cardshelp.ui.theme.CharcoalLight
import com.zacharris.cardshelp.ui.theme.Gold
import com.zacharris.cardshelp.ui.theme.MutedGrey
import com.zacharris.cardshelp.ui.theme.OffWhite

// panel that slides up from the bottom to choose one card.
// pick a suit with the tabs, then tap one of its 13 cards.
// cards already in the hand (usedCards) are faded and can't be picked, so no duplicates.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardPickerSheet(
    slotIndex: Int,
    currentCard: Card?,
    usedCards: Set<Card>,
    onPick: (Card) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var suit by remember { mutableStateOf(currentCard?.suit ?: Suit.SPADES) }

    // A, 2 ... 10, J, Q, K (the order of the Value enum)
    val values = Value.entries

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Card ${slotIndex + 1}",
                style = MaterialTheme.typography.titleLarge,
                color = OffWhite
            )
            Text(
                text = "Pick a suit, then a card. Cards already in your hand are faded.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGrey
            )

            Spacer(Modifier.height(16.dp))

            // suit tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Suit.entries.forEach { s ->
                    SuitTab(
                        suit = s,
                        selected = s == suit,
                        onClick = { suit = s },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // the 13 cards of the chosen suit, 7 per row
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = 7
                val gap = 8.dp
                val cardWidth = ((maxWidth - gap * (columns - 1)) / columns).coerceAtMost(64.dp)

                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    values.chunked(columns).forEach { rowValues ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            rowValues.forEach { value ->
                                val card = Card(suit, value)
                                val taken = card in usedCards
                                PlayingCard(
                                    card = card,
                                    width = cardWidth,
                                    selected = card == currentCard,
                                    dimmed = taken,
                                    onClick = if (taken) null else ({ onPick(card) })
                                )
                            }
                        }
                    }
                }
            }

            // empty this slot again
            if (currentCard != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onRemove) {
                    Text("Remove this card", color = MutedGrey)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuitTab(
    suit: Suit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CharcoalHigh else CharcoalLight,
        border = if (selected) BorderStroke(2.dp, Gold) else null
    ) {
        Text(
            text = suit.symbol,
            fontSize = 26.sp,
            // brighter red so it stands out on the dark tab
            color = if (suit.isRed) Color(0xFFFF4D5E) else OffWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }
}
