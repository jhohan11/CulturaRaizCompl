package com.culturaraiz.tv.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.culturaraiz.core.communication.SocketMessageType
import com.culturaraiz.core.model.CulturalContent
import com.culturaraiz.core.model.PlaybackCommand
import com.culturaraiz.core.model.PlaybackState
import com.culturaraiz.tv.data.TvWebSocketRepository
import com.culturaraiz.tv.player.TvPlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TvUiState(
    val serverConnected: Boolean = false,
    val currentContent: CulturalContent? = null,
    val playbackState: PlaybackState = PlaybackState.IDLE
)

class TvViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TvWebSocketRepository()
    val playerController = TvPlayerController(application)

    private val _uiState = MutableStateFlow(TvUiState())
    val uiState: StateFlow<TvUiState> = _uiState.asStateFlow()

    init {
        repository.connect(
            scope = viewModelScope,
            onConnectionChanged = { connected ->
                _uiState.update { it.copy(serverConnected = connected) }
            },
            onMessage = { message ->
                when (message.type) {
                    SocketMessageType.CONTENT_SELECTED -> {
                        message.content?.let { content ->
                            _uiState.update {
                                it.copy(
                                    currentContent = content,
                                    playbackState = PlaybackState.CONTENT_RECEIVED
                                )
                            }
                            playerController.load(content.videoUrl)
                            reportState(PlaybackState.CONTENT_RECEIVED)
                        }
                    }

                    SocketMessageType.PLAYBACK_COMMAND -> {
                        message.command?.let(::handleCommand)
                    }

                    else -> Unit
                }
            }
        )
    }

    fun handleCommand(command: PlaybackCommand) {
        val hasVideo = _uiState.value.currentContent?.videoUrl != null

        if (!hasVideo) {
            updateAndReport(PlaybackState.ERROR)
            return
        }

        when (command) {
            PlaybackCommand.PLAY -> {
                playerController.play()
                updateAndReport(PlaybackState.PLAYING)
            }

            PlaybackCommand.PAUSE -> {
                playerController.pause()
                updateAndReport(PlaybackState.PAUSED)
            }

            PlaybackCommand.STOP -> {
                playerController.stop()
                updateAndReport(PlaybackState.STOPPED)
            }
        }
    }

    private fun updateAndReport(state: PlaybackState) {
        _uiState.update { it.copy(playbackState = state) }
        reportState(state)
    }

    private fun reportState(state: PlaybackState) {
        viewModelScope.launch {
            repository.sendPlaybackState(state)
        }
    }

    override fun onCleared() {
        repository.close()
        playerController.release()
        super.onCleared()
    }
}
