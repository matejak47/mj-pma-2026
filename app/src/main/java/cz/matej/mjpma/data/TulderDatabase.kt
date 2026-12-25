package cz.matej.mjpma.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

// Hlavní třída databáze – říká, jaké tabulky (entity) databáze má a jaké DAO poskytuje.
// Je abstraktní, konkrétní implementaci vygeneruje Room při kompilaci.
@Database(
    entities = [User::class, Like::class, Message::class],
    version = 2,  // verze 2 = přidán sloupec photo
    exportSchema = false
)
abstract class TulderDatabase : RoomDatabase() {
    abstract fun tulderDao(): TulderDao
}
