package cz.matej.mjpma.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.matej.mjpma.ui.theme.InkMuted

// Přihlašovací obrazovka – jen logo a tlačítko (žádné heslo, přihlásí testovacího uživatele).
@Composable
fun LoginScreen(onLogin: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🔥", fontSize = 72.sp)
        Text("TULder", fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Text("Seznamka pro studenty TUL", color = InkMuted)
        Spacer(Modifier.height(48.dp))
        Button(onClick = onLogin, modifier = Modifier.width(220.dp)) {
            Text("Přihlásit se")
        }
    }
}
