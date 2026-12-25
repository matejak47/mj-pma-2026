package cz.matej.mjpma.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.matej.mjpma.data.TestData.ME
import cz.matej.mjpma.data.TulderDao
import cz.matej.mjpma.data.User
import cz.matej.mjpma.ui.theme.Glass
import cz.matej.mjpma.ui.theme.InkMuted

// Seznam mých matchů. Kliknutím na řádek se otevře chat.
@Composable
fun MatchesScreen(dao: TulderDao, onOpenChat: (User) -> Unit) {
    val matches by dao.getMatches(ME).collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Matche", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        if (matches.isEmpty()) {
            Text("Zatím žádný match. Zkus lajkovat! ❤️", color = InkMuted)
        }

        // LazyColumn = obdoba RecyclerView v Compose
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(matches) { user ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Glass, RoundedCornerShape(14.dp))
                        .clickable { onOpenChat(user) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(user.name, user.photo, 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(user.name, fontWeight = FontWeight.Bold)
                        Text("Fakulta ${user.faculty}", color = InkMuted)
                    }
                }
            }
        }
    }
}
