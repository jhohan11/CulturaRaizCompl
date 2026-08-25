package com.culturaraiz.core.communication

import kotlinx.serialization.json.Json

val CulturaRaizJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}
