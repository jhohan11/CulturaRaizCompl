package com.culturaraiz.core.model

import kotlinx.serialization.Serializable

@Serializable
data class CulturalContent(
    val id: String,
    val title: String,
    val description: String,
    val category: ContentCategory,
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
