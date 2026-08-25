package com.culturaraiz.mobile.data

import android.content.ContentResolver
import android.net.Uri
import com.culturaraiz.core.communication.CulturaRaizJson
import com.culturaraiz.core.communication.MediaUploadResponse
import com.culturaraiz.core.communication.SocketMessage
import com.culturaraiz.core.communication.SocketMessageType
import com.culturaraiz.core.model.ClientType
import com.culturaraiz.core.model.CulturalContent
import com.culturaraiz.core.model.PlaybackCommand
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CulturaRaizRepository(
    private val contentResolver: ContentResolver
) {
    companion object {
        const val SERVER_HOST = "10.0.2.2"
        const val SERVER_PORT = 8080
        const val HTTP_BASE_URL = "http://$SERVER_HOST:$SERVER_PORT"
    }

    private val client = HttpClient(CIO) {
        install(WebSockets)
        install(ContentNegotiation) {
            json(CulturaRaizJson)
        }
    }

    @Volatile
    private var sendMessage: (suspend (SocketMessage) -> Unit)? = null

    fun connect(
        scope: CoroutineScope,
        onServerConnectionChanged: (Boolean) -> Unit,
        onMessage: (SocketMessage) -> Unit
    ) {
        scope.launch {
            while (isActive) {
                try {
                    client.webSocket(
                        host = SERVER_HOST,
                        port = SERVER_PORT,
                        path = "/ws"
                    ) {
                        sendMessage = { message ->
                            val json = CulturaRaizJson.encodeToString(
                                SocketMessage.serializer(),
                                message
                            )
                            send(Frame.Text(json))
                        }

                        sendMessage?.invoke(
                            SocketMessage(
                                type = SocketMessageType.REGISTER,
                                sender = ClientType.MOBILE
                            )
                        )

                        onServerConnectionChanged(true)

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
                    onServerConnectionChanged(false)
                } finally {
                    sendMessage = null
                    onServerConnectionChanged(false)
                }

                delay(2_000)
            }
        }
    }

    suspend fun sendContent(content: CulturalContent) {
        sendMessage?.invoke(
            SocketMessage(
                type = SocketMessageType.CONTENT_SELECTED,
                sender = ClientType.MOBILE,
                content = content
            )
        ) ?: error("No hay conexión con el servidor")
    }

    suspend fun sendPlaybackCommand(command: PlaybackCommand) {
        sendMessage?.invoke(
            SocketMessage(
                type = SocketMessageType.PLAYBACK_COMMAND,
                sender = ClientType.MOBILE,
                command = command
            )
        ) ?: error("No hay conexión con el servidor")
    }

    suspend fun uploadMedia(uri: Uri): String {
        val mimeType = contentResolver.getType(uri).orEmpty()
        val extension = when {
            mimeType.contains("jpeg") -> "jpg"
            mimeType.contains("png") -> "png"
            mimeType.contains("webp") -> "webp"
            mimeType.contains("mp4") -> "mp4"
            mimeType.contains("webm") -> "webm"
            else -> uri.lastPathSegment?.substringAfterLast('.', "bin") ?: "bin"
        }

        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("No se pudo leer el archivo seleccionado")

        val response: MediaUploadResponse = client.post("$HTTP_BASE_URL/media/upload") {
            url {
                parameters.append("ext", extension)
            }

            headers.append(
                "Content-Type",
                ContentType.Application.OctetStream.toString()
            )

            setBody(bytes)
        }.body()

        return HTTP_BASE_URL + response.relativeUrl
    }

    fun close() {
        client.close()
    }
}
