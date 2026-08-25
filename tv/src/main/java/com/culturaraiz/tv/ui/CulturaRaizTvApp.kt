package com.culturaraiz.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.culturaraiz.core.model.PlaybackCommand
import com.culturaraiz.core.model.PlaybackState
import com.culturaraiz.tv.presentation.TvViewModel

private val TvBackground = Color(0xFF241A14)
private val TvGreen = Color(0xFF2F5D3A)
private val TvCream = Color(0xFFFFF4DE)
private val TvGold = Color(0xFFF0C27A)

@Composable
fun CulturaRaizTvApp(
    viewModel: TvViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TvBackground)
        ) {
            when {
                !uiState.serverConnected -> ConnectingScreen()
                uiState.currentContent == null -> WaitingScreen()
                else -> ContentScreen(
                    viewModel = viewModel,
                    playbackState = uiState.playbackState
                )
            }
        }
    }
}

@Composable
private fun ConnectingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "CulturaRaíz",
            color = TvCream,
            fontSize = 46.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Patrimonio cultural en pantalla",
            color = TvGold,
            fontSize = 24.sp
        )
        Spacer(Modifier.height(32.dp))
        Text("● Conectando al servidor…", color = Color(0xFFF2B36B), fontSize = 20.sp)
    }
}

@Composable
private fun WaitingScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "CulturaRaíz",
            color = TvCream,
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(32.dp))
        Text(
            "● Smart TV conectada",
            color = Color(0xFF91D19C),
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(18.dp))
        Text(
            "Esperando contenido cultural",
            color = TvCream,
            fontSize = 32.sp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Selecciona un contenido desde CulturaRaíz Mobile",
            color = Color(0xFFD8C6B4),
            fontSize = 20.sp
        )
    }
}

@Composable
private fun ContentScreen(
    viewModel: TvViewModel,
    playbackState: PlaybackState
) {
    val content = viewModel.uiState.value.currentContent ?: return
    val showPlayer = content.videoUrl != null &&
        (playbackState == PlaybackState.PLAYING || playbackState == PlaybackState.PAUSED)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(42.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "CulturaRaíz",
                color = TvCream,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "● Conectado",
                color = Color(0xFF91D19C),
                fontSize = 18.sp
            )
        }

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(36.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxSize()
                    .background(Color.Black, RoundedCornerShape(18.dp))
            ) {
                if (showPlayer) {
                    AndroidView(
                        factory = { context ->
                            PlayerView(context).apply {
                                player = viewModel.playerController.player
                                useController = false
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = content.imageUrl,
                        contentDescription = content.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    content.title,
                    color = TvCream,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    content.category.displayName,
                    color = TvGold,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    content.description,
                    color = Color(0xFFE6D8C9),
                    fontSize = 21.sp,
                    lineHeight = 30.sp
                )

                if (content.videoUrl != null) {
                    Spacer(Modifier.height(28.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Button(onClick = { viewModel.handleCommand(PlaybackCommand.PLAY) }) {
                            Text("▶ Reproducir")
                        }
                        Button(onClick = { viewModel.handleCommand(PlaybackCommand.PAUSE) }) {
                            Text("⏸ Pausa")
                        }
                        Button(onClick = { viewModel.handleCommand(PlaybackCommand.STOP) }) {
                            Text("■ Detener")
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text(
                    "Estado: ${playbackStateLabel(playbackState)}",
                    color = Color(0xFF91D19C),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun playbackStateLabel(state: PlaybackState): String = when (state) {
    PlaybackState.IDLE -> "Lista"
    PlaybackState.CONTENT_RECEIVED -> "Contenido recibido"
    PlaybackState.PLAYING -> "Reproduciendo"
    PlaybackState.PAUSED -> "Pausado"
    PlaybackState.STOPPED -> "Detenido"
    PlaybackState.ERROR -> "Error"
}
