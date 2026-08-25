package com.culturaraiz.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class PlaybackCommand {
    PLAY,
    PAUSE,
    STOP
}
