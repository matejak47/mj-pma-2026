package cz.matej.mjpma.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.matej.mjpma.data.TestData
import cz.matej.mjpma.data.TestData.ME
import cz.matej.mjpma.data.TulderDao
import cz.matej.mjpma.data.User
import cz.matej.mjpma.ui.theme.Accent
import kotlinx.coroutines.launch

// Můj profil. Slouží pro obojí:
//  - isNew = true  → registrace (vytvoření nového profilu, INSERT)
//  - isNew = false → úprava profilu (UPDATE) + zrušení účtu (DELETE)
@Composable
fun ProfileScreen(dao: TulderDao, isNew: Boolean, onSaved: () -> Unit, onDeleted: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Hodnoty formuláře
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Při otevření úpravy načteme můj profil z DB a vyplníme formulář
    LaunchedEffect(Unit) {
        dao.getUser(ME)?.let {
            name = it.name; age = it.age.toString(); faculty = it.faculty; bio = it.bio; photo = it.photo
        }
    }

    // Výběr fotky z galerie (podobně jako wiki 011, bez oprávnění v manifestu).
    // OpenDocument + takePersistableUriPermission = fotka zůstane dostupná i po restartu aplikace.
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            photo = it.toString()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(if (isNew) "Vytvoř si profil" else "Můj profil", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Avatar(name.ifEmpty { "?" }, photo, 120.dp)
        OutlinedButton(onClick = { pickPhoto.launch(arrayOf("image/*")) }) { Text("Vybrat fotku z galerie") }

        OutlinedTextField(name, { name = it }, label = { Text("Jméno") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            age, { age = it }, label = { Text("Věk") }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        OutlinedTextField(faculty, { faculty = it }, label = { Text("Fakulta (např. FM)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(bio, { bio = it }, label = { Text("O mně") }, modifier = Modifier.fillMaxWidth())

        Button(onClick = {
            val ageNumber = age.toIntOrNull()
            if (name.isBlank() || ageNumber == null) {
                Toast.makeText(context, "Vyplň jméno a věk", Toast.LENGTH_SHORT).show()
                return@Button
            }
            val user = User(ME, name, ageNumber, faculty, bio, photo)
            scope.launch {
                if (isNew) {
                    dao.insertUser(user)
                    // Nový profil dostane připravené lajky a chaty od testovacích uživatelů
                    TestData.insertLikesAndChats(dao)
                } else {
                    dao.updateUser(user)
                }
                Toast.makeText(context, "Profil uložen", Toast.LENGTH_SHORT).show()
                onSaved()
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Uložit") }

        if (!isNew) {
            TextButton(onClick = { showDeleteDialog = true }) { Text("Zrušit účet", color = Accent) }
        }
    }

    // Potvrzovací dialog před smazáním účtu
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Zrušit účet?") },
            text = { Text("Smaže se tvůj profil, lajky i všechny zprávy. Tuto akci nelze vrátit.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        dao.deleteAccount(ME)
                        onDeleted()
                    }
                }) { Text("Smazat", color = Accent) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Zpět") } }
        )
    }
}
