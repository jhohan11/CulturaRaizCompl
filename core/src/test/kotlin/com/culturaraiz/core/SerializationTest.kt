package com.culturaraiz.core

import com.culturaraiz.core.communication.CulturaRaizJson
import com.culturaraiz.core.communication.SocketMessage
import com.culturaraiz.core.communication.SocketMessageType
import com.culturaraiz.core.model.ClientType
import com.culturaraiz.core.model.ContentCategory
import com.culturaraiz.core.model.CulturalContent
import com.culturaraiz.core.model.PlaybackCommand
import org.junit.Assert.assertEquals
import org.junit.Test

class SerializationTest {

    @Test
    fun culturalContentRoundTrip() {
        val content = CulturalContent(
            id = "1",
            title = "Artesanía regional",
            description = "Contenido cultural de prueba.",
            category = ContentCategory.HANDICRAFT
        )

        val json = CulturaRaizJson.encodeToString(CulturalContent.serializer(), content)
        val decoded = CulturaRaizJson.decodeFromString(CulturalContent.serializer(), json)

        assertEquals(content, decoded)
    }

    @Test
    fun playbackCommandCanBeSerialized() {
        val message = SocketMessage(
            type = SocketMessageType.PLAYBACK_COMMAND,
            sender = ClientType.MOBILE,
            command = PlaybackCommand.PLAY
        )

        val json = CulturaRaizJson.encodeToString(SocketMessage.serializer(), message)

        check("PLAYBACK_COMMAND" in json)
        check("PLAY" in json)
    }
}
