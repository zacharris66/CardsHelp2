package com.zacharris.cardshelp.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "sessions")
data class GameSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: String
)