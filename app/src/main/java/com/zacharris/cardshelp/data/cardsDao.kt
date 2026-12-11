package com.zacharris.cardshelp.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query

@Dao
interface CardsDao {

    @Query("SELECT * FROM previousHands")
    fun getAllPreviousHands(): List<PreviousHands>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(hand: PreviousHands)

    // Following are for Game Session insertion and queries
    @Insert
    suspend fun insertSession(session: GameSession): Long

    @Query("SELECT * FROM sessions ORDER BY id DESC")
    suspend fun getAllSessions(): List<GameSession>

    @Query("SELECT * FROM sessions ORDER BY id DESC LIMIT 1")
    suspend fun getLatestSession(): GameSession?

    @Query("SELECT * FROM previousHands WHERE sessionId = :sessionId")
    suspend fun getHandsForSession(sessionId: Long): List<PreviousHands>

}