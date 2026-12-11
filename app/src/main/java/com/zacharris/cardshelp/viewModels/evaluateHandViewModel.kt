package com.zacharris.cardshelp.viewModels

import android.os.Build
import androidx.annotation.RequiresApi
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
import com.zacharris.cardshelp.data.PreviousHands
import com.zacharris.cardshelp.data.Suit
import com.zacharris.cardshelp.data.Value
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import com.zacharris.cardshelp.data.GameSession

class evaluateHandViewModel(
    private val repository: CardsRepository,
) : ViewModel()
{
    // allow the card to sustain through both dropdown menus of card selection
    var selectedSuits by mutableStateOf(
        List<Suit?>(5) { null }
    )
        private set

    // we need this one too for the second drop down menu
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

    // status shown under the buttons ("Reading cards...", "Found 5 cards")
    var statusMessage by mutableStateOf<String?>(null)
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

    // sends photo bytes to Gemini and fills the dropdowns
    fun readCardsFrom(bytes: ByteArray) {
        statusMessage = "Reading cards..."
        viewModelScope.launch {
            try {
                val cards = GeminiCardReader.readCards(bytes)
                    .mapNotNull { label -> Card.fromLabel(label) }

                clearHand()
                cards.take(5).forEachIndexed { i, card ->
                    updateSuit(i, card.suit)
                    updateValue(i, card.value)
                }
                statusMessage = "Found ${cards.size} cards"
            } catch (e: Exception) {
                statusMessage = "Couldn't read cards: ${e.message}"
            }
        }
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

    //Function:  clears the drop down menus
    fun clearHand() {

        // clear suits
        selectedSuits = List(5) { null }

        // clear card values
        selectedValues = List(5) { null }

        // clear hand result
        handResult = null

        // clear error messages
        errorMessage = null
    }

    // Function: flexible evaluate function for camera or dropdown menu cards
    // unsure how the camera cards will get evaluated so this should be flexible for that
    @RequiresApi(Build.VERSION_CODES.O)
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

        // ensure no duplicates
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

    // Function: processes the dropdown menu cards and calls the previous function to evaluate
    @RequiresApi(Build.VERSION_CODES.O)
    fun evaluateSelectedCards() {
        // clear previous error messages
        errorMessage = null

        // clear previous result
        handResult = null

        // empty list to hold card data
        val cards = mutableListOf<Card>()

        // for each card drop down
        for (i in 0 until 5) {

            val suit = selectedSuits[i]
            val value = selectedValues[i]

            // ensure value and suit selected
            if (suit == null || value == null) {
                errorMessage = "All cards must be selected."
                return
            }

            // create applicable cards from menus
            cards.add(Card(suit, value))
        }

        // calls the previous evaluate function
        evaluateHand(cards)
    }

    @RequiresApi(Build.VERSION_CODES.O)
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
