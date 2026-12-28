package cz.matej.myapp014achristmasapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Vánoční barvy: tmavě zelené pozadí, zlatá tlačítka
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFFFD54F),
                    background = Color(0xFF0B3D20),
                    surface = Color(0xFF0B3D20)
                )
            ) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalendarScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}
