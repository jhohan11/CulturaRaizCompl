package com.culturaraiz.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class ContentCategory(val displayName: String) {
    TRADITION("Tradiciones"),
    FESTIVITY("Festividades"),
    HANDICRAFT("Artesanías"),
    GASTRONOMY("Gastronomía"),
    MUSIC("Música"),
    HERITAGE("Patrimonio"),
    HISTORY("Historia")
}
