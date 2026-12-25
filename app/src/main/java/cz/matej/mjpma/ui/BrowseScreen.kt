package cz.matej.mjpma.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.matej.mjpma.data.Like
import cz.matej.mjpma.data.TestData.ME
import cz.matej.mjpma.data.TulderDao
import cz.matej.mjpma.ui.theme.Accent
import cz.matej.mjpma.ui.theme.Glass
import cz.matej.mjpma.ui.theme.InkMuted
import kotlinx.coroutines.launch

// Procházení uživatelů – vždy se ukáže první uživatel, kterého jsem ještě neohodnotil.
@Composable
fun BrowseScreen(dao: TulderDao) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Seznam se načítá z DB a sám se aktualizuje po každém lajku (Flow).
    val users by dao.getUsersToBrowse(ME).collectAsState(initial = emptyList())
    val user = users.firstOrNull()

    if (user == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Už jsi prošel všechny studenty 🎉", color = InkMuted)
        }
        return
    }

    // Uloží like / dislike. Když mi ten člověk dal like taky → match.
    fun rate(isLike: Boolean) = scope.launch {
        dao.insertLike(Like(ME, user.id, isLike))
        if (isLike && dao.likesMe(user.id, ME)) {
            Toast.makeText(context, "Máte match s ${user.name}! 💜", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Karta uživatele
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Glass, RoundedCornerShape(26.dp))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Avatar(user.name, user.photo, 160.dp)
            Spacer(Modifier.height(16.dp))
            Text("${user.name}, ${user.age}", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Fakulta: ${user.faculty}", color = InkMuted)
            Spacer(Modifier.height(12.dp))
            Text(user.bio)
        }

        Spacer(Modifier.height(32.dp))

        // Tlačítka ❌ a ❤️
        Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
            Button(
                onClick = { rate(false) },
                modifier = Modifier.size(72.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
            ) { Text("❌", fontSize = 24.sp) }

            Button(
                onClick = { rate(true) },
                modifier = Modifier.size(72.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) { Text("❤️", fontSize = 24.sp) }
        }
    }
}
