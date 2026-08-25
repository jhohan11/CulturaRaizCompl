package com.culturaraiz.core.communication

import kotlinx.serialization.Serializable

@Serializable
enum class SocketMessageType {
    REGISTER,
    CONTENT_SELECTED,
    PLAYBACK_COMMAND,
    PLAYBACK_STATUS,
    CONNECTION_STATUS,
    ERROR
}
