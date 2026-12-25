# TULder – seznamka pro studenty TUL

Semestrální projekt z předmětu PMA 2026. Android aplikace pro seznamování studentů Technické univerzity v Liberci.

Samostatná verze s lokální databází (Room) a testovacími uživateli, bez napojení na Shibboleth.

## Spuštění

1. Naklonovat repozitář a otevřít složku v **Android Studiu**.
2. Počkat na **Gradle Sync**.
3. Spustit konfiguraci **app** na emulátoru nebo telefonu (Run ▶).
4. Kliknout na **Přihlásit se**. Žádné heslo není potřeba.

Testovací data (10 studentů, lajky, matche a rozepsané chaty) se do databáze vloží **automaticky při prvním spuštění**.

Pro kreslené avatary je potřeba internet. Bez internetu se místo nich zobrazí iniciála jména.

## Co aplikace umí

- **Procházení studentů**: ❤️ / ❌. Když se lajknete oba, vznikne **match**.
- **Matche a chat**: seznam matchů a posílání zpráv.
- **Můj profil**: úprava údajů a fotka z galerie.
- **Zrušení účtu**: smaže profil, lajky i zprávy. Při dalším přihlášení se vytvoří nový profil (registrace).

### Testovací scénář

- Hned po přihlášení jsou v záložce **Matche** 4 hotové matche s rozepsanými chaty: Jakub, Ondřej, Lukáš a Eliška.
- Tereza, Klára, Natálie a Anna ti už daly like. Když jim při procházení dáš ❤️, vznikne nový match.
- Petr ti like nedal, takže s ním match nevznikne.

Pro návrat do výchozího stavu stačí aplikaci odinstalovat nebo v nastavení telefonu smazat její data.

## Technologie

- Kotlin a Jetpack Compose
- Room 3 (SQLite) a KSP: tabulky `users`, `likes`, `messages`
- Coroutines a Flow: UI se samo obnoví při změně dat v DB
- Coil: načítání obrázků (avatary DiceBear, fotka z galerie)

## Struktura

```
app/src/main/java/cz/matej/mjpma/
├── MainActivity.kt          – navigace mezi obrazovkami + vložení testovacích dat
├── data/
│   ├── User.kt, Like.kt, Message.kt   – entity (tabulky)
│   ├── TulderDao.kt                   – všechny SQL dotazy (INSERT, SELECT, UPDATE, DELETE)
│   ├── TulderDatabase.kt              – Room databáze
│   ├── TulderDatabaseInstance.kt      – singleton databáze
│   └── TestData.kt                    – testovací (mock) data
└── ui/
    ├── LoginScreen.kt, BrowseScreen.kt, MatchesScreen.kt
    ├── ChatScreen.kt, ProfileScreen.kt
    └── Avatar.kt
```

Databázi lze za běhu prohlížet v Android Studiu: **View → Tool Windows → App Inspection → Databases**.
