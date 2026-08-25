package com.culturaraiz.mobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.culturaraiz.mobile.ui.SuccessGreen
import com.culturaraiz.mobile.ui.SoftRed

@Composable
fun ConnectionCard(
    tvConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val background = if (tvConnected) Color(0xFFEAF4E8) else Color(0xFFF9E8E6)
    val indicator = if (tvConnected) SuccessGreen else SoftRed

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(16.dp))
            .border(1.dp, indicator.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "●",
            color = indicator,
            style = MaterialTheme.typography.titleMedium
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (tvConnected) "Smart TV conectada" else "Smart TV desconectada",
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (tvConnected) {
                    "Lista para recibir contenido"
                } else {
                    "Abre CulturaRaíz TV para comenzar"
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
