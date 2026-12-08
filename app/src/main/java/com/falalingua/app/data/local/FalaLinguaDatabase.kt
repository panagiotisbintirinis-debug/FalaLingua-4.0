package com.falalingua.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PhraseEntity::class],
    version = 4,
    exportSchema = false
)
abstract class FalaLinguaDatabase : RoomDatabase() {
    abstract fun phraseDao(): PhraseDao
}
