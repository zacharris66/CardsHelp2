package com.zacharris.cardshelp.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zacharris.cardshelp.ai.GeminiCardReader
import com.zacharris.cardshelp.cardLogic.HandType
import com.zacharris.cardshelp.cardLogic.evaluate
import com.zacharris.cardshelp.data.Card
import com.zacharris.cardshelp.data.CardsRepository
import com.zacharris.cardshelp.data.GameSession
import com.zacharris.cardshelp.data.PreviousHands
import com.zacharris.cardshelp.data.Suit
import com.zacharris.cardshelp.data.Value
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class evaluateHandViewModel(
    private val repository: CardsRepository,
) : ViewModel()
{
    // suit chosen for each of the 5 card slots (null = not chosen yet)
    var selectedSuits by mutableStateOf(
        List<Suit?>(5) { null }
    )
        private set

    // value chosen for each of the 5 card slots (null = not chosen yet)
    var selectedValues by mutableStateOf(
        List<Value?>(5) { null }
    )
        private set

    // stores the hand type returned by evaluate function
    var handResult by mutableStateOf<HandType?>(null)
        private set

    // stores error messages for bad hands
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // status shown under the cards ("Found 5 cards...")
    var statusMessage by mutableStateOf<String?>(null)
        private set

    // true while Gemini is reading a photo (the screen shows a spinner)
    var isReading by mutableStateOf(false)
        private set

    // the game that new hands are saved into
    var currentSession by mutableStateOf<GameSession?>(null)
        private set

    init {
        // when the app opens, continue the latest game (or start the first one)
        viewModelScope.launch {
            currentSession = repository.getLatestSession() ?: createSession()
        }
    }

    // creates a new game in the database and returns it with its new id
    private suspend fun createSession(): GameSession {
        val session = GameSession(startedAt = LocalDateTime.now().toString())
        val newId = repository.insertSession(session)
        return session.copy(id = newId)
    }

    fun startNewGame() {
        clearHand()
        statusMessage = null
        viewModelScope.launch {
            currentSession = createSession()
        }
    }

    // sends photo bytes to Gemini and fills the card slots
    fun readCardsFrom(bytes: ByteArray) {
        if (isReading) return
        isReading = true
        statusMessage = null
        errorMessage = null

        viewModelScope.launch {
            try {
                val cards = GeminiCardReader.readCards(bytes)
                    .mapNotNull { label -> Card.fromLabel(label) }
                    .distinct()

                clearHand()
                cards.take(5).forEachIndexed { i, card ->
                    setCard(i, card)
                }
                statusMessage = when {
                    cards.isEmpty() -> "No cards found. Tap a card to choose it."
                    cards.size < 5 -> "Found ${cards.size} cards. Tap the empty spots to add the rest."
                    else -> "Found ${cards.size} cards. Tap any card to change it."
                }
            } catch (e: Exception) {
                statusMessage = "Couldn't read cards: ${e.message}"
            } finally {
                isReading = false
            }
        }
    }

    // sets one whole card (suit + value) in a slot, used by the card picker
    fun setCard(index: Int, card: Card) {
        selectedSuits = selectedSuits.toMutableList().also { it[index] = card.suit }
        selectedValues = selectedValues.toMutableList().also { it[index] = card.value }

        // the hand changed, so the old result no longer applies
        handResult = null
        errorMessage = null
    }

    // empties one slot again
    fun removeCard(index: Int) {
        selectedSuits = selectedSuits.toMutableList().also { it[index] = null }
        selectedValues = selectedValues.toMutableList().also { it[index] = null }
        handResult = null
        errorMessage = null
    }

    // Function: allow changes to card suit
    fun updateSuit(index: Int, suit: Suit) {
        val updatedSuits = selectedSuits.toMutableList()
        updatedSuits[index] = suit
        selectedSuits = updatedSuits

        // clear hand result on card change
        handResult = null
    }

    // Function: allows changes to card value
    fun updateValue(index: Int, value: Value) {
        val updatedValues = selectedValues.toMutableList()
        updatedValues[index] = value
        selectedValues = updatedValues

        // clear hand result on card change
        handResult = null
    }

    // Function: clears all card slots
    fun clearHand() {
        selectedSuits = List(5) { null }
        selectedValues = List(5) { null }
        handResult = null
        errorMessage = null
    }

    // Function: flexible evaluate function for camera or picked cards
    fun evaluateHand(cards: List<Card>) {
        // clear previous error messages
        errorMessage = null

        // clear previous result
        handResult = null

        // ensure 5 cards
        if (cards.size != 5) {
            errorMessage = "A hand must contain exactly five cards."
            return
        }

        // ensure no duplicates (the picker prevents this, kept as a safety net)
        if (cards.distinct().size != 5) {
            errorMessage = "You cannot select the same card twice."
            return
        }

        // evaluate cards
        val result = evaluate(cards)

        // use to display handtype to screen
        handResult = result

        // save the cards and int hand rank to room
        addPreviousHand(cards, result.rank)
    }

    // Function: builds the hand from the 5 slots and evaluates it
    fun evaluateSelectedCards() {
        errorMessage = null
        handResult = null

        val cards = mutableListOf<Card>()

        for (i in 0 until 5) {
            val suit = selectedSuits[i]
            val value = selectedValues[i]

            // ensure value and suit selected
            if (suit == null || value == null) {
                errorMessage = "All cards must be selected."
                return
            }

            cards.add(Card(suit, value))
        }

        evaluateHand(cards)
    }

    fun addPreviousHand(cards: List<Card>, rank: Int) {
        viewModelScope.launch {
            // in case a hand is evaluated before the game finished loading
            val session = currentSession ?: createSession().also { currentSession = it }

            repository.insertPreviousHand(
                PreviousHands(
                    LocalDateTime.now().toString(),
                    cards,
                    rank,
                    session.id
                )
            )
        }
    }
}
