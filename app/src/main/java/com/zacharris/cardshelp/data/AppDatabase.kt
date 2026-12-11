package com.zacharris.cardshelp.data

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [PreviousHands::class, GameSession::class], version = 2)

@ColumnTypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cardsDao():
            CardsDao
}