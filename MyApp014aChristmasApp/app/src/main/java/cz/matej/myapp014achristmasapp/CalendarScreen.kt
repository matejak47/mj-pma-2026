package cz.matej.myapp014achristmasapp

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// 1. DataStore (jako ve wiki 008c) – uloží se, která okýnka už jsou otevřená
val Context.dataStore by preferencesDataStore(name = "advent_calendar")

// 2. Klíč: množina čísel otevřených okýnek, např. {"1", "2", "5"}
private val OPENED_KEY = stringSetPreferencesKey("OPENED_DAYS")

private val ChristmasRed = Color(0xFFC62828)
private val ChristmasGreen = Color(0xFF2E7D32)

@Composable
fun CalendarScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 3. Čtení z DataStore jako Flow – po každé změně se obrazovka sama překreslí
    val opened by context.dataStore.data
        .map { it[OPENED_KEY] ?: emptySet() }
        .collectAsState(initial = emptySet())

    // Číslo okýnka, jehož přání se právě zobrazuje v dialogu (null = dialog zavřený)
    var shownDay by remember { mutableStateOf<Int?>(null) }

    // Odpočet do Štědrého dne
    val today = LocalDate.now()
    var christmasEve = LocalDate.of(today.year, 12, 24)
    if (today.isAfter(christmasEve)) christmasEve = christmasEve.plusYears(1)
    val daysLeft = ChronoUnit.DAYS.between(today, christmasEve)

    // V prosinci jde otevřít jen okýnko, jehož den už nastal. Mimo prosinec jdou otevřít všechna.
    fun canOpen(day: Int) = today.monthValue != 12 || today.dayOfMonth >= day

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🎄 Adventní kalendář 🎄", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            if (daysLeft == 0L) "Dnes je Štědrý den! 🎁" else "Do Štědrého dne zbývá $daysLeft dní",
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Mřížka 24 okýnek (4 sloupce)
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(24) { index ->
                val day = index + 1
                val isOpened = day.toString() in opened
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .background(if (isOpened) ChristmasGreen else ChristmasRed, RoundedCornerShape(12.dp))
                        .clickable {
                            if (canOpen(day)) {
                                // 4. Zápis do DataStore – přidáme den do množiny otevřených
                                scope.launch { context.dataStore.edit { it[OPENED_KEY] = opened + day.toString() } }
                                shownDay = day
                            } else {
                                Toast.makeText(context, "Na okýnko $day si ještě počkej! ⏳", Toast.LENGTH_SHORT).show()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (isOpened) "⭐" else "$day", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Smazání DataStore → všechna okýnka se znovu zavřou
        TextButton(onClick = { scope.launch { context.dataStore.edit { it.clear() } } }) {
            Text("Zavřít všechna okýnka")
        }
    }

    // Dialog s přáním + sdílení (implicitní intent ACTION_SEND jako ve wiki 015)
    shownDay?.let { day ->
        val wish = Wishes.list[day - 1]
        AlertDialog(
            onDismissRequest = { shownDay = null },
            title = { Text("$day. prosinec") },
            text = { Text(wish, fontSize = 18.sp, textAlign = TextAlign.Center) },
            confirmButton = { TextButton(onClick = { shownDay = null }) { Text("Zavřít") } },
            dismissButton = {
                TextButton(onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "🎄 $day. prosinec: $wish")
                    }
                    context.startActivity(Intent.createChooser(intent, "Sdílet přání"))
                }) { Text("Sdílet") }
            }
        )
    }
}
