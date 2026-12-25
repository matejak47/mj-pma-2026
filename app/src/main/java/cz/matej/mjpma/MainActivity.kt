package cz.matej.mjpma

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import cz.matej.mjpma.data.TestData
import cz.matej.mjpma.data.TulderDatabaseInstance
import cz.matej.mjpma.data.User
import cz.matej.mjpma.ui.BrowseScreen
import cz.matej.mjpma.ui.ChatScreen
import cz.matej.mjpma.ui.LoginScreen
import cz.matej.mjpma.ui.MatchesScreen
import cz.matej.mjpma.ui.ProfileScreen
import cz.matej.mjpma.ui.theme.MJPMA2026Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Získání databáze (singleton) a DAO
        val dao = TulderDatabaseInstance.getDatabase(this).tulderDao()

        // Při prvním spuštění je DB prázdná → vložíme testovací data
        lifecycleScope.launch {
            if (dao.countUsers() == 0) {
                dao.insertUsers(TestData.users)
                TestData.likes.forEach { dao.insertLike(it) }
                TestData.messages.forEach { dao.insertMessage(it) }
            }
        }

        setContent {
            MJPMA2026Theme {
                // Navigace: aktuální obrazovka je uložená v proměnné
                // "login" | "register" | "browse" | "matches" | "profile" | "chat"
                var screen by remember { mutableStateOf("login") }
                var chatWith by remember { mutableStateOf<User?>(null) }
                val scope = rememberCoroutineScope()

                // Systémové tlačítko zpět z chatu vrátí na seznam matchů
                BackHandler(enabled = screen == "chat") { screen = "matches" }

                Scaffold(
                    bottomBar = {
                        // Spodní lišta jen na hlavních obrazovkách
                        if (screen == "browse" || screen == "matches" || screen == "profile") {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = screen == "browse",
                                    onClick = { screen = "browse" },
                                    icon = { Text("🔥") },
                                    label = { Text("Procházet") }
                                )
                                NavigationBarItem(
                                    selected = screen == "matches",
                                    onClick = { screen = "matches" },
                                    icon = { Text("💬") },
                                    label = { Text("Matche") }
                                )
                                NavigationBarItem(
                                    selected = screen == "profile",
                                    onClick = { screen = "profile" },
                                    icon = { Text("👤") },
                                    label = { Text("Profil") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(Modifier.fillMaxSize().padding(innerPadding)) {
                        when (screen) {
                            // Po přihlášení: když můj profil v DB neexistuje (zrušený účet) → registrace
                            "login" -> LoginScreen(onLogin = {
                                scope.launch {
                                    screen = if (dao.getUser(TestData.ME) == null) "register" else "browse"
                                }
                            })
                            "register" -> ProfileScreen(dao, isNew = true,
                                onSaved = { screen = "browse" }, onDeleted = {})
                            "profile" -> ProfileScreen(dao, isNew = false,
                                onSaved = {}, onDeleted = { screen = "login" })
                            "browse" -> BrowseScreen(dao)
                            "matches" -> MatchesScreen(dao, onOpenChat = { user ->
                                chatWith = user
                                screen = "chat"
                            })
                            "chat" -> ChatScreen(dao, chatWith!!, onBack = { screen = "matches" })
                        }
                    }
                }
            }
        }
    }
}
