package cz.matej.mjpma.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.matej.mjpma.data.Message
import cz.matej.mjpma.data.TestData.ME
import cz.matej.mjpma.data.TulderDao
import cz.matej.mjpma.data.User
import cz.matej.mjpma.ui.theme.Brand
import cz.matej.mjpma.ui.theme.Glass
import kotlinx.coroutines.launch

// Chat s jedním matchem.
@Composable
fun ChatScreen(dao: TulderDao, other: User, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val messages by dao.getChat(ME, other.id).collectAsState(initial = emptyList())
    var text by remember { mutableStateOf("") }

    // imePadding = obsah se posune nad klávesnici
    Column(Modifier.fillMaxSize().imePadding().padding(16.dp)) {
        // Hlavička: zpět + jméno
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Zpět") }
            Avatar(other.name, other.photo, 40.dp)
            Spacer(Modifier.width(12.dp))
            Text(other.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        // Zprávy – moje vpravo fialově, cizí vlevo
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMine = msg.fromUserId == ME
                Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
                    Text(
                        msg.text,
                        modifier = Modifier
                            .background(if (isMine) Brand else Glass, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Psaní nové zprávy
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Napiš zprávu…") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (text.isNotBlank()) {
                    val message = Message(fromUserId = ME, toUserId = other.id, text = text)
                    scope.launch { dao.insertMessage(message) }
                    text = ""
                }
            }) { Text("Odeslat") }
        }
    }
}
