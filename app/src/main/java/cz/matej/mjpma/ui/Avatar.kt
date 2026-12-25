package cz.matej.mjpma.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import cz.matej.mjpma.ui.theme.Accent
import cz.matej.mjpma.ui.theme.Brand

// Kulatá profilová fotka. Pod fotkou je vždy první písmeno jména –
// když fotka chybí (nebo není internet), je vidět aspoň písmeno.
@Composable
fun Avatar(name: String, photo: String?, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Brand, Accent))),
        contentAlignment = Alignment.Center
    ) {
        Text(name.take(1), fontSize = (size.value / 2.5).sp, fontWeight = FontWeight.Bold)
        if (photo != null) {
            // AsyncImage (knihovna Coil) stáhne obrázek z internetu / načte z galerie na pozadí
            AsyncImage(
                model = photo,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        }
    }
}
