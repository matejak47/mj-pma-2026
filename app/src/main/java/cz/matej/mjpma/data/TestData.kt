package cz.matej.mjpma.data

// Testovací (mock) data. Vloží se do databáze při prvním spuštění aplikace.
object TestData {

    // ID přihlášeného uživatele – login je jen tlačítko, vždy jsme přihlášeni jako uživatel 1.
    const val ME = 1

    // Kreslený avatar z DiceBear – podle jména (seed) se vygeneruje vždy stejný obrázek.
    private fun avatar(name: String) = "https://api.dicebear.com/9.x/adventurer/png?seed=$name"

    val users = listOf(
        User(1, "Matěj", 23, "FM", "Já – přihlášený testovací uživatel."),
        User(2, "Tereza", 21, "EF", "Ráda cestuju a piju dobrou kávu ☕", avatar("Tereza")),
        User(3, "Jakub", 22, "FS", "Strojař, víkendy na kole po Jizerkách 🚴", avatar("Jakub")),
        User(4, "Klára", 20, "FUA", "Architektura, kreslení a fotky 📷", avatar("Klára")),
        User(5, "Ondřej", 24, "FM", "Programátor, hraju deskovky 🎲", avatar("Ondřej")),
        User(6, "Natálie", 22, "FP", "Budoucí učitelka, miluju psy 🐶", avatar("Natálie")),
        User(7, "Lukáš", 23, "FT", "Textilák a basketbalista 🏀", avatar("Lukáš")),
        User(8, "Anna", 21, "FZS", "Zdravotnictví, běhání a jóga 🧘", avatar("Anna")),
        User(9, "Petr", 25, "EF", "Ekonom, hledám parťáka na lezení 🧗", avatar("Petr")),
        User(10, "Eliška", 20, "FM", "Mechatronika a sci-fi knížky 🚀", avatar("Eliška"))
    )

    // Hotové matche (like oběma směry) – mají i rozepsaný chat.
    private val matchedIds = listOf(3, 5, 7, 10)

    // Tito mi dali like, ale já jim ještě ne → match vznikne, až jim při procházení dám ❤️.
    // (Petr = 9 mi like nedal → u něj match nevznikne.)
    private val likesMeIds = listOf(2, 4, 6, 8)

    val likes =
        matchedIds.flatMap { listOf(Like(it, ME, true), Like(ME, it, true)) } +
        likesMeIds.map { Like(it, ME, true) }

    // Připravené konverzace s matchi. sentAt = pořadí zpráv.
    val messages = listOf(
        Message(fromUserId = 3, toUserId = ME, text = "Ahoj, taky jezdíš na kole?", sentAt = 1),
        Message(fromUserId = ME, toUserId = 3, text = "Jasně, hlavně na Ještěd 😄", sentAt = 2),
        Message(fromUserId = 3, toUserId = ME, text = "Super, nechceš v sobotu vyrazit?", sentAt = 3),

        Message(fromUserId = 5, toUserId = ME, text = "Čau! Hraješ deskovky?", sentAt = 4),
        Message(fromUserId = ME, toUserId = 5, text = "Jo, Catan a Carcassonne 🎲", sentAt = 5),
        Message(fromUserId = 5, toUserId = ME, text = "Ve čtvrtek je deskovkový večer na kolejích, přijď!", sentAt = 6),

        Message(fromUserId = ME, toUserId = 7, text = "Ahoj Lukáši, hraješ basket za školu?", sentAt = 7),
        Message(fromUserId = 7, toUserId = ME, text = "Jo, trénujeme v hale na Harcově 🏀", sentAt = 8),

        Message(fromUserId = 10, toUserId = ME, text = "Ahoj, taky jsi z FM? 🙂", sentAt = 9),
        Message(fromUserId = ME, toUserId = 10, text = "Jo, informatika. Ty mechatronika?", sentAt = 10),
        Message(fromUserId = 10, toUserId = ME, text = "Přesně! Nezajdeme na kafe do menzy?", sentAt = 11)
    )

    // Vloží testovací lajky a zprávy pro přihlášeného uživatele.
    // Volá se při prvním spuštění a po registraci nového profilu.
    suspend fun insertLikesAndChats(dao: TulderDao) {
        likes.forEach { dao.insertLike(it) }
        messages.forEach { dao.insertMessage(it) }
    }
}
