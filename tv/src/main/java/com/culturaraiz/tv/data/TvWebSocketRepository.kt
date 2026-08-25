package com.culturaraiz.tv.data

import com.culturaraiz.core.communication.CulturaRaizJson
import com.culturaraiz.core.communication.SocketMessage
import com.culturaraiz.core.communication.SocketMessageType
import com.culturaraiz.core.model.ClientType
import com.culturaraiz.core.model.PlaybackState
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.serialization.kotlinx.json.json
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TvWebSocketRepository {

    companion object {
        private const val HOST = "10.0.2.2"
        private const val PORT = 8080
    }

    private val client = HttpClient(CIO) {
        install(WebSockets)
        install(ContentNegotiation) {
            json(CulturaRaizJson)
        }
    }

    @Volatile
    private var sender: (suspend (SocketMessage) -> Unit)? = null

    fun connect(
        scope: CoroutineScope,
        onConnectionChanged: (Boolean) -> Unit,
        onMessage: (SocketMessage) -> Unit
    ) {
        scope.launch {
            while (isActive) {
                try {
                    client.webSocket(host = HOST, port = PORT, path = "/ws") {
                        sender = { message ->
                            val json = CulturaRaizJson.encodeToString(
                                SocketMessage.serializer(),
                                message
                            )
                            send(Frame.Text(json))
                        }

                        sender?.invoke(
                            SocketMessage(
                                type = SocketMessageType.REGISTER,
                                sender = ClientType.TV
                            )
                        )
                        onConnectionChanged(true)

                        for (frame in incoming) {
                            if (frame is Frame.Text) {
                                runCatching {
                                    CulturaRaizJson.decodeFromString(
                                        SocketMessage.serializer(),
                                        frame.readText()
                                    )
                                }.onSuccess(onMessage)
                            }
                        }
                    }
                } catch (_: Exception) {
                    onConnectionChanged(false)
                } finally {
                    sender = null
                    onConnectionChanged(false)
                }

                delay(2_000)
            }
        }
    }

    suspend fun sendPlaybackState(state: PlaybackState) {
        sender?.invoke(
            SocketMessage(
                type = SocketMessageType.PLAYBACK_STATUS,
                sender = ClientType.TV,
                playbackState = state
            )
        )
    }

    fun close() {
        client.close()
    }
}
