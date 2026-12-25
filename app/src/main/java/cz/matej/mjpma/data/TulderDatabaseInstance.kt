package cz.matej.mjpma.data

import android.content.Context
import androidx.room3.Room

// Singleton – v celé aplikaci existuje jen jedna instance databáze.
object TulderDatabaseInstance {

    // @Volatile = změnu hodnoty hned uvidí všechna vlákna
    @Volatile
    private var INSTANCE: TulderDatabase? = null

    // Vrátí instanci databáze. Pokud ještě neexistuje, vytvoří ji.
    fun getDatabase(context: Context): TulderDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                TulderDatabase::class.java,
                "tulder_database"
            )
                // Při změně verze databáze se stará smaže a vytvoří znovu (testovací data se vloží znovu)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
            INSTANCE = instance
            instance
        }
    }
}
