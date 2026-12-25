package cz.matej.mjpma.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

// DAO = rozhraní se všemi dotazy do databáze. Room podle anotací vygeneruje implementaci.
// Funkce vracející Flow se automaticky "obnovují" – když se data v DB změní, UI se překreslí.
@Dao
interface TulderDao {

    // ---------- INSERT ----------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: Like)

    @Insert
    suspend fun insertMessage(message: Message)

    // Vytvoření nového profilu (registrace)
    @Insert
    suspend fun insertUser(user: User)

    // ---------- UPDATE ----------

    // Uložení změn v profilu – Room najde řádek podle primárního klíče (id) a přepíše ho.
    @Update
    suspend fun updateUser(user: User)

    // ---------- DELETE ----------

    @Query("DELETE FROM likes WHERE fromUserId = :id OR toUserId = :id")
    suspend fun deleteLikesOf(id: Int)

    @Query("DELETE FROM messages WHERE fromUserId = :id OR toUserId = :id")
    suspend fun deleteMessagesOf(id: Int)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUser(id: Int)

    // Zrušení účtu = smazání uživatele i všech jeho lajků a zpráv.
    // @Transaction = proběhne buď všechno, nebo nic.
    @Transaction
    suspend fun deleteAccount(id: Int) {
        deleteLikesOf(id)
        deleteMessagesOf(id)
        deleteUser(id)
    }

    // ---------- SELECT ----------

    // Počet uživatelů – podle toho poznáme, jestli je DB prázdná a je potřeba vložit testovací data.
    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    // Načtení jednoho uživatele (null = neexistuje, např. po zrušení účtu)
    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUser(id: Int): User?

    // Uživatelé k procházení = všichni kromě mě, které jsem ještě neohodnotil.
    @Query("""
        SELECT * FROM users
        WHERE id != :me
          AND id NOT IN (SELECT toUserId FROM likes WHERE fromUserId = :me)
    """)
    fun getUsersToBrowse(me: Int): Flow<List<User>>

    // Dal mi daný uživatel like? (Použijeme hned po mém lajku → pokud ano, je to match.)
    @Query("SELECT EXISTS(SELECT 1 FROM likes WHERE fromUserId = :other AND toUserId = :me AND isLike = 1)")
    suspend fun likesMe(other: Int, me: Int): Boolean

    // Moje matche = uživatelé, kterým jsem dal like JÁ a zároveň oni MNĚ.
    @Query("""
        SELECT * FROM users
        WHERE id IN (SELECT toUserId FROM likes WHERE fromUserId = :me AND isLike = 1)
          AND id IN (SELECT fromUserId FROM likes WHERE toUserId = :me AND isLike = 1)
    """)
    fun getMatches(me: Int): Flow<List<User>>

    // Všechny zprávy mezi mnou a druhým uživatelem, seřazené od nejstarší.
    @Query("""
        SELECT * FROM messages
        WHERE (fromUserId = :me AND toUserId = :other)
           OR (fromUserId = :other AND toUserId = :me)
        ORDER BY sentAt
    """)
    fun getChat(me: Int, other: Int): Flow<List<Message>>
}
