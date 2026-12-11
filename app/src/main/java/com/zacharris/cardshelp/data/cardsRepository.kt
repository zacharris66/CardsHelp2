package com.zacharris.cardshelp.data

class CardsRepository (
    private val cardsDao: CardsDao
) {
    suspend fun getAllPreviousHands() : List<PreviousHands> {
        return cardsDao.getAllPreviousHands()
    }

    suspend fun insertPreviousHand(hand: PreviousHands) {
        cardsDao.insert(hand)
    }

    // Adds Game Sessions
    suspend fun insertSession(session: GameSession): Long = cardsDao.insertSession(session)

    suspend fun getAllSessions(): List<GameSession> = cardsDao.getAllSessions()

    suspend fun getLatestSession(): GameSession? = cardsDao.getLatestSession()

    suspend fun getHandsForSession(sessionId: Long): List<PreviousHands> =
        cardsDao.getHandsForSession(sessionId)
}