package com.zacharris.cardshelp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zacharris.cardshelp.ui.theme.CasinoRed
import com.zacharris.cardshelp.ui.theme.FeltGreen
import com.zacharris.cardshelp.ui.theme.FeltGreenDark
import com.zacharris.cardshelp.ui.theme.Gold
import com.zacharris.cardshelp.ui.theme.OffWhite
import com.zacharris.cardshelp.ui.theme.RailBrown
import com.zacharris.cardshelp.ui.theme.WineRed
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// green felt strip used behind the mini cards in the past hands list
val FeltStripBrush = Brush.verticalGradient(listOf(FeltGreen, FeltGreenDark))

// a poker table: wooden rail around a green felt middle with a faint gold line
@Composable
fun FeltTable(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(RailBrown)
            .padding(6.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.radialGradient(listOf(FeltGreen, FeltGreenDark)))
            .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        content = content
    )
}

// top bar shared by both screens: optional back button, title, gold subtitle, actions,
// and a red accent line underneath
@Composable
fun AppTopBar(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (navigation != null) {
                navigation()
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = Gold
                    )
                }
            }
            actions()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Brush.horizontalGradient(listOf(WineRed, CasinoRed, WineRed)))
        )
    }
}

// "2026-12-11T19:42:05.123" -> "Dec 11, 7:42 PM"
fun formatTimestamp(iso: String): String =
    runCatching {
        LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("MMM d, h:mm a"))
    }.getOrElse {
        iso.substringBefore('.').replace('T', ' ')
    }
