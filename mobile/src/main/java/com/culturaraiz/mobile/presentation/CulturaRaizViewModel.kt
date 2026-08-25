package com.culturaraiz.mobile.presentation

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.culturaraiz.core.communication.SocketMessageType
import com.culturaraiz.core.model.ContentCategory
import com.culturaraiz.core.model.CulturalContent
import com.culturaraiz.core.model.PlaybackCommand
import com.culturaraiz.core.model.PlaybackState
import com.culturaraiz.mobile.data.CulturaRaizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class MobileUiState(
    val contents: List<CulturalContent> = emptyList(),
    val serverConnected: Boolean = false,
    val tvConnected: Boolean = false,
    val playbackState: PlaybackState = PlaybackState.IDLE,
    val activeContentId: String? = null,
    val isLoading: Boolean = false,
    val message: String? = null
)

class CulturaRaizViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CulturaRaizRepository(application.contentResolver)

    private val _uiState = MutableStateFlow(
        MobileUiState(contents = sampleContents())
    )
    val uiState: StateFlow<MobileUiState> = _uiState.asStateFlow()

    init {
        repository.connect(
            scope = viewModelScope,
            onServerConnectionChanged = { connected ->
                _uiState.update {
                    it.copy(
                        serverConnected = connected,
                        tvConnected = if (connected) it.tvConnected else false
                    )
                }
            },
            onMessage = { socketMessage ->
                when (socketMessage.type) {
                    SocketMessageType.CONNECTION_STATUS -> {
                        _uiState.update {
                            it.copy(tvConnected = socketMessage.message == "TV_CONNECTED")
                        }
                    }

                    SocketMessageType.PLAYBACK_STATUS -> {
                        _uiState.update {
                            it.copy(
                                playbackState = socketMessage.playbackState ?: PlaybackState.IDLE
                            )
                        }
                    }

                    else -> Unit
                }
            }
        )
    }

    fun createContent(
        title: String,
        description: String,
        category: ContentCategory,
        imageUri: Uri?,
        videoUri: Uri?,
        onSuccess: () -> Unit
    ) {
        if (title.isBlank() || description.isBlank()) {
            showMessage("Completa el título y la descripción.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }

            runCatching {
                val imageUrl = imageUri?.let { repository.uploadMedia(it) }
                val videoUrl = videoUri?.let { repository.uploadMedia(it) }

                CulturalContent(
                    id = UUID.randomUUID().toString(),
                    title = title.trim(),
                    description = description.trim(),
                    category = category,
                    imageUrl = imageUrl,
                    videoUrl = videoUrl
                )
            }.onSuccess { content ->
                _uiState.update {
                    it.copy(
                        contents = listOf(content) + it.contents,
                        isLoading = false,
                        message = "Contenido guardado correctamente."
                    )
                }
                onSuccess()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = error.message ?: "No se pudo guardar el contenido."
                    )
                }
            }
        }
    }

    fun sendContentToTv(content: CulturalContent) {
        if (!_uiState.value.tvConnected) {
            showMessage("Abre CulturaRaíz TV antes de enviar contenido.")
            return
        }

        viewModelScope.launch {
            runCatching { repository.sendContent(content) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            activeContentId = content.id,
                            playbackState = PlaybackState.IDLE,
                            message = "Contenido enviado a la TV."
                        )
                    }
                }
                .onFailure { showMessage(it.message ?: "No se pudo enviar el contenido.") }
        }
    }

    fun sendPlaybackCommand(command: PlaybackCommand) {
        viewModelScope.launch {
            runCatching { repository.sendPlaybackCommand(command) }
                .onFailure { showMessage(it.message ?: "No se pudo enviar el comando.") }
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }

    private fun sampleContents(): List<CulturalContent> {
        val base = CulturaRaizRepository.HTTP_BASE_URL
        return listOf(
            CulturalContent(
                id = "sample-artesania",
                title = "Artesanía regional",
                description = "La elaboración artesanal forma parte del patrimonio cultural transmitido por generaciones. Cada pieza refleja técnicas, identidad y memoria de la comunidad.",
                category = ContentCategory.HANDICRAFT,
                imageUrl = "$base/media/sample_artesania.jpg",
                videoUrl = "$base/media/sample_cultura.mp4"
            ),
            CulturalContent(
                id = "sample-festividad",
                title = "Fiesta tradicional",
                description = "Las festividades comunitarias reúnen música, gastronomía, vestimenta y prácticas que fortalecen la identidad cultural.",
                category = ContentCategory.FESTIVITY,
                imageUrl = "$base/media/sample_artesania.jpg",
                videoUrl = "$base/media/sample_cultura.mp4"
            ),
            CulturalContent(
                id = "sample-gastronomia",
                title = "Gastronomía tradicional",
                description = "Recetas, ingredientes y técnicas culinarias que se conservan como parte del patrimonio cultural de la región.",
                category = ContentCategory.GASTRONOMY,
                imageUrl = "$base/media/sample_artesania.jpg",
                videoUrl = "$base/media/sample_cultura.mp4"
            )
        )
    }
}
