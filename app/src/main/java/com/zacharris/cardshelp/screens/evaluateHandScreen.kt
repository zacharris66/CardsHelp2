package com.zacharris.cardshelp.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.zacharris.cardshelp.cardLogic.HandType
import com.zacharris.cardshelp.data.Card
import com.zacharris.cardshelp.ui.components.AppTopBar
import com.zacharris.cardshelp.ui.components.CardPickerSheet
import com.zacharris.cardshelp.ui.components.FeltTable
import com.zacharris.cardshelp.ui.components.PlayingCard
import com.zacharris.cardshelp.ui.theme.CasinoRed
import com.zacharris.cardshelp.ui.theme.Gold
import com.zacharris.cardshelp.ui.theme.MutedGrey
import com.zacharris.cardshelp.ui.theme.OffWhite
import com.zacharris.cardshelp.viewModels.evaluateHandViewModel
import java.io.File

@Composable
fun EvaluateHandScreen(
    modifier: Modifier = Modifier,
    viewModel: evaluateHandViewModel,
    onOpenViewPastHands: () -> Unit
) {
    val context = LocalContext.current
    val testPhotos: List<String> = remember {
        context.assets.list("test_hands")?.sorted().orEmpty()
    }

    // which card slot (0-4) has the picker open, null = closed.
    // rememberSaveable keeps it open through a rotation
    var pickerSlot by rememberSaveable { mutableStateOf<Int?>(null) }

    // where the camera app saves the photo
    val photoUri: Uri = remember {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(dir, "hand.jpg"))
    }

    // opens the device's camera app
    val takePhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            // read the saved photo's bytes and send to gemini
            val bytes = context.contentResolver.openInputStream(photoUri)?.use { stream -> stream.readBytes() }

            // delete the photo file right away
            context.contentResolver.delete(photoUri, null, null)

            if (bytes != null) {
                viewModel.readCardsFrom(bytes)
            }
        }
    }

    // the five slots as cards, null where nothing is chosen yet
    val hand: List<Card?> = List(5) { i ->
        val suit = viewModel.selectedSuits[i]
        val value = viewModel.selectedValues[i]
        if (suit != null && value != null) Card(suit, value) else null
    }
    val isReading = viewModel.isReading
    val canEvaluate = !isReading && hand.all { it != null }

    val onScan = { takePhoto.launch(photoUri) }
    val onSample = { name: String ->
        val bytes = context.assets.open("test_hands/$name").use { it.readBytes() }
        viewModel.readCardsFrom(bytes)
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = "CardsHelp",
            subtitle = viewModel.currentSession?.let { "Game ${it.id}" } ?: "Loading game…",
            actions = {
                TextButton(onClick = { viewModel.startNewGame() }, enabled = !isReading) {
                    Text("New Game", color = Gold)
                }
                TextButton(onClick = onOpenViewPastHands) {
                    Text("History", color = OffWhite)
                }
            }
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // landscape: table on the left, controls on the right
            val wide = maxWidth > maxHeight && maxWidth >= 560.dp

            if (wide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        HandTable(
                            hand = hand,
                            isReading = isReading,
                            statusMessage = viewModel.statusMessage,
                            onCardClick = { pickerSlot = it }
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PhotoButtons(!isReading, testPhotos, onScan, onSample)
                        EvaluateControls(
                            canEvaluate = canEvaluate,
                            onEvaluate = { viewModel.evaluateSelectedCards() },
                            onClear = { viewModel.clearHand() }
                        )
                        ResultPanel(viewModel.handResult, viewModel.errorMessage)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HandTable(
                        hand = hand,
                        isReading = isReading,
                        statusMessage = viewModel.statusMessage,
                        onCardClick = { pickerSlot = it }
                    )
                    PhotoButtons(!isReading, testPhotos, onScan, onSample)
                    EvaluateControls(
                        canEvaluate = canEvaluate,
                        onEvaluate = { viewModel.evaluateSelectedCards() },
                        onClear = { viewModel.clearHand() }
                    )
                    ResultPanel(viewModel.handResult, viewModel.errorMessage)
                }
            }
        }
    }

    // card picker for the tapped slot
    pickerSlot?.let { slot ->
        CardPickerSheet(
            slotIndex = slot,
            currentCard = hand[slot],
            usedCards = hand.filterIndexed { i, _ -> i != slot }.filterNotNull().toSet(),
            onPick = { card ->
                viewModel.setCard(slot, card)
                pickerSlot = null
            },
            onRemove = {
                viewModel.removeCard(slot)
                pickerSlot = null
            },
            onDismiss = { pickerSlot = null }
        )
    }
}

// the felt table with the 5 cards on it
@Composable
private fun HandTable(
    hand: List<Card?>,
    isReading: Boolean,
    statusMessage: String?,
    onCardClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    FeltTable(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "YOUR HAND",
                style = MaterialTheme.typography.labelLarge,
                color = Gold
            )

            Spacer(Modifier.height(12.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                // fit 5 cards across, but don't let them get huge on tablets
                val gap = 8.dp
                val cardWidth = ((maxWidth - gap * 4) / 5).coerceAtMost(84.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally)
                ) {
                    hand.forEachIndexed { i, card ->
                        PlayingCard(
                            card = card,
                            width = cardWidth,
                            onClick = if (isReading) null else ({ onCardClick(i) })
                        )
                    }
                }

                // dark overlay + spinner while Gemini reads the photo
                if (isReading) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Gold,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Reading cards…", color = OffWhite)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (!isReading && statusMessage != null) statusMessage else "Tap a card to choose it",
                style = MaterialTheme.typography.bodySmall,
                color = OffWhite.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// "Scan Cards" (camera) and "Sample Photo" (test images in assets/test_hands)
@Composable
private fun PhotoButtons(
    enabled: Boolean,
    testPhotos: List<String>,
    onScan: () -> Unit,
    onSample: (String) -> Unit
) {
    val goldBorder = BorderStroke(1.dp, Gold.copy(alpha = 0.6f))
    val goldText = ButtonDefaults.outlinedButtonColors(contentColor = Gold)
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onScan,
            enabled = enabled,
            modifier = Modifier.weight(1f),
            border = goldBorder,
            colors = goldText
        ) {
            Text("Scan Cards")
        }

        Box(modifier = Modifier.weight(1f)) {
            OutlinedButton(
                onClick = { showMenu = true },
                enabled = enabled && testPhotos.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                border = goldBorder,
                colors = goldText
            ) {
                Text("Sample Photo ▾")
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                testPhotos.forEach { name ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            showMenu = false
                            onSample(name)
                        }
                    )
                }
            }
        }
    }
}

// big red Evaluate button + small Clear button
@Composable
private fun EvaluateControls(
    canEvaluate: Boolean,
    onEvaluate: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onEvaluate,
            enabled = canEvaluate,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("EVALUATE HAND", style = MaterialTheme.typography.labelLarge)
        }
        TextButton(onClick = onClear) {
            Text("Clear hand", color = MutedGrey)
        }
    }
}

// result card: hand name in gold + strength bar out of 10
@Composable
private fun ResultPanel(result: HandType?, errorMessage: String?) {
    when {
        errorMessage != null -> {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        result != null -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, Gold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "YOUR HAND IS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedGrey
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = result.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Gold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { result.rank / 10f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CasinoRed,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Strength ${result.rank} of 10",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite
                    )
                }
            }
        }

        else -> {
            Text(
                text = "Choose five cards, then tap Evaluate.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedGrey,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}
