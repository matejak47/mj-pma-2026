package cz.matej.mjpma.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Tabulka zpráv v chatu mezi dvěma uživateli.
@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,      // ID zprávy, generuje se automaticky
    val fromUserId: Int,                                   // Kdo zprávu poslal
    val toUserId: Int,                                     // Komu
    val text: String,                                      // Text zprávy
    val sentAt: Long = System.currentTimeMillis()          // Čas odeslání (kvůli řazení)
)
