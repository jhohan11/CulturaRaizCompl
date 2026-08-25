package com.culturaraiz.core.communication

import kotlinx.serialization.Serializable

@Serializable
data class MediaUploadResponse(
    val relativeUrl: String
)
