# MyApp014aChristmasApp – Adventní kalendář 🎄

Vánoční úloha (issue #14) z předmětu PMA 2026.

## Co aplikace umí

- 24 okýnek. Po kliknutí se otevře dialog s vánočním přáním nebo tipem na daný den.
- V prosinci jde otevřít jen okýnko, jehož den už nastal. Mimo prosinec jdou otevřít všechna, aby šla aplikace vyzkoušet kdykoli.
- Otevřená okýnka zezelenají a ukáže se na nich ⭐. Aplikace si je **pamatuje i po zavření** (DataStore).
- Odpočet dní do Štědrého dne.
- Tlačítko **Sdílet** pošle přání dál (implicitní intent `ACTION_SEND`).
- Tlačítko **Zavřít všechna okýnka** smaže uložená data.

## Použité principy z předmětu

- **DataStore (Preferences)**: ukládání otevřených okýnek, viz wiki 008c.
- **AlertDialog**: zobrazení přání.
- **Implicitní intent** `ACTION_SEND` + Chooser: sdílení, viz wiki 015.
- **Toast**: hláška u zamčeného okýnka.
- **Coroutines a Flow**: čtení a zápis DataStore bez blokování UI.
- **Jetpack Compose**: `LazyVerticalGrid` (mřížka okýnek).

## Soubory

```
app/src/main/java/cz/matej/myapp014achristmasapp/
├── MainActivity.kt     – spuštění, vánoční barvy
├── CalendarScreen.kt   – mřížka okýnek, DataStore, dialog, sdílení
└── Wishes.kt           – 24 textů za okýnky
```

## Spuštění

V Android Studiu otevřít **tuto složku** (`MyApp014aChristmasApp`), počkat na Gradle Sync a spustit **app**.
