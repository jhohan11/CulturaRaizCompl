package com.culturaraiz.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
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
private val TvMutedText = Color(0xFFE6D8C9)
private val TvSuccess = Color(0xFF91D19C)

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
            .padding(horizontal = 48.dp, vertical = 34.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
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
            Box(
                modifier = Modifier
                    .background(TvGreen.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text("● Conectado", color = TvSuccess, fontSize = 15.sp)
            }
        }

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(40.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1.55f)
                    .fillMaxSize()
                    .background(Color.Black, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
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
                    .weight(0.9f)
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
                    color = TvMutedText,
                    fontSize = 22.sp,
                    lineHeight = 31.sp
                )

                if (content.videoUrl != null) {
                    Spacer(Modifier.height(30.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TvPlaybackButton(
                            label = "▶ Play",
                            onClick = { viewModel.handleCommand(PlaybackCommand.PLAY) },
                            modifier = Modifier.weight(1f)
                        )
                        TvPlaybackButton(
                            label = "⏸ Pause",
                            onClick = { viewModel.handleCommand(PlaybackCommand.PAUSE) },
                            modifier = Modifier.weight(1f)
                        )
                        TvPlaybackButton(
                            label = "■ Stop",
                            onClick = { viewModel.handleCommand(PlaybackCommand.STOP) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))
                PlaybackStatus(playbackState)
            }
        }
    }
}

@Composable
private fun TvPlaybackButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }

    Button(
        onClick = onClick,
        modifier = modifier
            .scale(if (isFocused) 1.07f else 1f)
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) TvGold else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .heightIn(min = 58.dp)
            .widthIn(min = 118.dp)
    ) {
        Text(label, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PlaybackStatus(playbackState: PlaybackState) {
    Row(
        modifier = Modifier
            .background(TvGreen.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Estado", color = TvMutedText, fontSize = 17.sp)
        Text(
            playbackStateLabel(playbackState),
            color = TvSuccess,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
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
