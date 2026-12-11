package com.zacharris.cardshelp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.zacharris.cardshelp.data.Card
import com.zacharris.cardshelp.data.Suit
import com.zacharris.cardshelp.data.Value
import com.zacharris.cardshelp.ui.theme.CardWhite
import com.zacharris.cardshelp.ui.theme.CasinoRed
import com.zacharris.cardshelp.ui.theme.Gold
import com.zacharris.cardshelp.ui.theme.SuitBlack
import com.zacharris.cardshelp.ui.theme.SuitRed
import com.zacharris.cardshelp.ui.theme.WineRed

// symbol printed on the card for each suit
val Suit.symbol: String
    get() = when (this) {
        Suit.HEARTS -> "♥"
        Suit.DIAMONDS -> "♦"
        Suit.SPADES -> "♠"
        Suit.CLUBS -> "♣"
    }

// hearts and diamonds are printed in red
val Suit.isRed: Boolean
    get() = this == Suit.HEARTS || this == Suit.DIAMONDS

// short rank printed in the card's corner
val Value.label: String
    get() = when (this) {
        Value.ACE -> "A"
        Value.TWO -> "2"
        Value.THREE -> "3"
        Value.FOUR -> "4"
        Value.FIVE -> "5"
        Value.SIX -> "6"
        Value.SEVEN -> "7"
        Value.EIGHT -> "8"
        Value.NINE -> "9"
        Value.TEN -> "10"
        Value.JACK -> "J"
        Value.QUEEN -> "Q"
        Value.KING -> "K"
    }

// draws one playing card. card = null draws a face-down card with a "?"
// width sets the size; height is always 1.4x width like a real card
@Composable
fun PlayingCard(
    card: Card?,
    modifier: Modifier = Modifier,
    width: Dp = 64.dp,
    selected: Boolean = false,
    dimmed: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val height = width * 1.4f
    val shape = RoundedCornerShape(width * 0.12f)
    val density = LocalDensity.current
    val cornerFont = with(density) { (width * 0.24f).toSp() }
    val centerFont = with(density) { (width * if (width < 56.dp) 0.42f else 0.48f).toSp() }

    val borderColor = when {
        selected -> Gold
        card == null -> Gold.copy(alpha = 0.5f)
        else -> Color(0xFFD6D3CC)
    }
    val borderWidth = if (selected) 3.dp else 1.dp

    Box(
        modifier = modifier
            .size(width, height)
            .alpha(if (dimmed) 0.25f else 1f)
            .shadow(if (dimmed) 0.dp else 3.dp, shape)
            .clip(shape)
            .then(
                if (card == null) Modifier.background(Brush.linearGradient(listOf(CasinoRed, WineRed)))
                else Modifier.background(CardWhite)
            )
            .border(borderWidth, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        if (card == null) {
            CardBack(width, centerFont)
        } else {
            CardFace(card, width, cornerFont, centerFont)
        }
    }
}

@Composable
private fun BoxScope.CardFace(card: Card, width: Dp, cornerFont: TextUnit, centerFont: TextUnit) {
    val color = if (card.suit.isRed) SuitRed else SuitBlack

    // top-left corner
    CornerMark(card, color, cornerFont, Modifier.align(Alignment.TopStart).padding(width * 0.07f))

    // big suit in the middle
    Text(
        text = card.suit.symbol,
        color = color,
        fontSize = centerFont,
        modifier = Modifier.align(Alignment.Center)
    )

    // upside-down bottom-right corner, only on bigger cards so small ones stay readable
    if (width >= 56.dp) {
        CornerMark(
            card, color, cornerFont,
            Modifier.align(Alignment.BottomEnd).padding(width * 0.07f).rotate(180f)
        )
    }
}

@Composable
private fun CornerMark(card: Card, color: Color, fontSize: TextUnit, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = card.value.label,
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            lineHeight = fontSize
        )
        Text(
            text = card.suit.symbol,
            color = color,
            fontSize = fontSize,
            lineHeight = fontSize
        )
    }
}

@Composable
private fun BoxScope.CardBack(width: Dp, fontSize: TextUnit) {
    // thin inner frame like the back of a casino card
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(width * 0.08f)
            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(width * 0.07f))
    )
    Text(
        text = "?",
        color = Color.White.copy(alpha = 0.9f),
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.align(Alignment.Center)
    )
}
