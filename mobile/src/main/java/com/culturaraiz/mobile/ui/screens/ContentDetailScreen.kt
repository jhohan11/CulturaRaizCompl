package com.culturaraiz.mobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.culturaraiz.core.model.CulturalContent
import com.culturaraiz.core.model.PlaybackCommand
import com.culturaraiz.core.model.PlaybackState
import com.culturaraiz.mobile.ui.components.ConnectionCard

@Composable
fun ContentDetailScreen(
    contentPadding: PaddingValues,
    content: CulturalContent,
    tvConnected: Boolean,
    isActiveContent: Boolean,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onShowOnTv: () -> Unit,
    onCommand: (PlaybackCommand) -> Unit
) {
    var showConfirmation by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Volver")
        }

        AsyncImage(
            model = content.imageUrl,
            contentDescription = content.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentScale = ContentScale.Crop
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                content.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                content.category.displayName,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(content.description, style = MaterialTheme.typography.bodyLarge)
            if (content.videoUrl != null) {
                Text("Video disponible", fontWeight = FontWeight.Medium)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Conexión Smart TV",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            ConnectionCard(tvConnected = tvConnected)
            Button(
                onClick = { showConfirmation = true },
                enabled = tvConnected,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Mostrar en TV", fontWeight = FontWeight.SemiBold)
            }
        }

        if (isActiveContent) {
            PlaybackPanel(
                playbackState = playbackState,
                videoAvailable = content.videoUrl != null,
                onCommand = onCommand
            )
        }
    }

    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = { showConfirmation = false },
            title = { Text("Mostrar contenido en TV") },
            text = {
                Text("Se enviará “${content.title}” a CulturaRaíz TV.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmation = false
                        onShowOnTv()
                    }
                ) {
                    Text("Enviar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmation = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun PlaybackPanel(
    playbackState: PlaybackState,
    videoAvailable: Boolean,
    onCommand: (PlaybackCommand) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Control de reproducción",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (videoAvailable) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onCommand(PlaybackCommand.PLAY) },
                        modifier = Modifier.weight(1f)
                    ) { Text("▶ Play") }

                    OutlinedButton(
                        onClick = { onCommand(PlaybackCommand.PAUSE) },
                        modifier = Modifier.weight(1f)
                    ) { Text("⏸ Pause") }

                    OutlinedButton(
                        onClick = { onCommand(PlaybackCommand.STOP) },
                        modifier = Modifier.weight(1f)
                    ) { Text("■ Stop") }
                }
            } else {
                Text("Este contenido no tiene video.")
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                )
            ) {
                Text(
                    text = "Estado TV · ${playbackState.displayName()}",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun PlaybackState.displayName(): String = when (this) {
    PlaybackState.IDLE -> "Lista"
    PlaybackState.CONTENT_RECEIVED -> "Contenido recibido"
    PlaybackState.PLAYING -> "Reproduciendo"
    PlaybackState.PAUSED -> "Pausado"
    PlaybackState.STOPPED -> "Detenido"
    PlaybackState.ERROR -> "Error"
}
