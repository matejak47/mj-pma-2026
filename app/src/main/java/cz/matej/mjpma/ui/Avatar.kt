package cz.matej.mjpma.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import cz.matej.mjpma.ui.theme.Accent
import cz.matej.mjpma.ui.theme.Brand

// Kolečko s počátečním písmenem jména – náhrada za profilovou fotku.
@Composable
fun Avatar(name: String, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(Brush.linearGradient(listOf(Brand, Accent)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(name.first().toString(), fontSize = (size.value / 2.5).sp, fontWeight = FontWeight.Bold)
    }
}
