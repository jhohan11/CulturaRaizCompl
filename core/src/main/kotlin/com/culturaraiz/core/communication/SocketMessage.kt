package com.culturaraiz.core.communication

import com.culturaraiz.core.model.ClientType
import com.culturaraiz.core.model.CulturalContent
import com.culturaraiz.core.model.PlaybackCommand
import com.culturaraiz.core.model.PlaybackState
import kotlinx.serialization.Serializable

@Serializable
data class SocketMessage(
    val type: SocketMessageType,
    val sender: ClientType,
    val content: CulturalContent? = null,
    val command: PlaybackCommand? = null,
    val playbackState: PlaybackState? = null,
    val message: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
