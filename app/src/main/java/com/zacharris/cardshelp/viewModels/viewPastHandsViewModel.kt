package com.zacharris.cardshelp.viewModels

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zacharris.cardshelp.data.CardsRepository
import com.zacharris.cardshelp.data.GameSession
import com.zacharris.cardshelp.data.PreviousHands
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class viewPastHandsViewModel(
    private val repository: CardsRepository
) : ViewModel()
{
    private val _hands = mutableStateOf<List<PreviousHands>>(emptyList())
    val hands: State<List<PreviousHands>> = _hands

    // every game, newest first (for the filter menu)
    var sessions by mutableStateOf<List<GameSession>>(emptyList())
        private set

    // which game is shown; null means "All games"
    var selectedSessionId by mutableStateOf<Long?>(null)
        private set

    // selectLatest = true jumps to the newest game (used when the screen opens)
    fun refreshHands(selectLatest: Boolean = false) {
        viewModelScope.launch {
            try {
                sessions = repository.getAllSessions()
                if (selectLatest) {
                    selectedSessionId = sessions.firstOrNull()?.id
                }

                val id = selectedSessionId
                _hands.value = withContext(Dispatchers.IO) {
                    if (id == null) repository.getAllPreviousHands()
                    else repository.getHandsForSession(id)
                }
            } catch (e: Exception) {
                println("Failed to fetch previous hands")
            }
        }
    }

    fun selectSession(id: Long?) {
        selectedSessionId = id
        refreshHands()
    }
}