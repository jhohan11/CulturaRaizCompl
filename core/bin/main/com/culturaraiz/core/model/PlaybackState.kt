package com.culturaraiz.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class PlaybackState {
    IDLE,
    CONTENT_RECEIVED,
    PLAYING,
    PAUSED,
    STOPPED,
    ERROR
}
