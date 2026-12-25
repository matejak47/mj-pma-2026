package cz.matej.mjpma.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Tabulka uživatelů (studentů). Každá instance = jeden řádek v tabulce.
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int,       // ID uživatele (testovací data mají ID pevně daná)
    val name: String,              // Jméno
    val age: Int,                  // Věk
    val faculty: String,           // Fakulta TUL (FM, FS, EF, ...)
    val bio: String,               // Krátký popis o sobě
    val photo: String? = null      // Fotka: odkaz na avatar z internetu nebo obrázek z galerie (null = bez fotky)
)
