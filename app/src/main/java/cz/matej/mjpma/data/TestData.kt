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

    // Tito uživatelé mi už dali like → když jim ho při procházení vrátím, vznikne match.
    // Navíc jsem si s Jakubem (3) už lajkli oba → jeden match je hotový hned od začátku.
    val likes = listOf(
        Like(2, ME, true),
        Like(4, ME, true),
        Like(6, ME, true),
        Like(8, ME, true),
        Like(3, ME, true),
        Like(ME, 3, true)
    )

    // Pár zpráv, aby chat s Jakubem nebyl prázdný.
    val messages = listOf(
        Message(fromUserId = 3, toUserId = ME, text = "Ahoj, taky jezdíš na kole?", sentAt = 1),
        Message(fromUserId = ME, toUserId = 3, text = "Jasně, hlavně na Ještěd 😄", sentAt = 2)
    )
}
