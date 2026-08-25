package com.culturaraiz.server

import com.culturaraiz.core.communication.CulturaRaizJson
import com.culturaraiz.core.communication.MediaUploadResponse
import com.culturaraiz.core.communication.SocketMessage
import com.culturaraiz.core.communication.SocketMessageType
import com.culturaraiz.core.model.ClientType
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticFiles
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receiveChannel
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.pingPeriod
import io.ktor.server.websocket.timeout
import io.ktor.server.websocket.webSocket
import io.ktor.utils.io.readRemaining
import io.ktor.utils.io.core.readBytes
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import java.io.File
import java.util.UUID
import kotlin.time.Duration.Companion.seconds

fun main() {
    embeddedServer(
        factory = Netty,
        host = "0.0.0.0",
        port = 8080,
        module = Application::culturaRaizModule
    ).start(wait = true)
}

fun Application.culturaRaizModule() {
    val mediaDirectory = File("storage/media").apply { mkdirs() }
    ensureSampleMedia(mediaDirectory)

    install(ContentNegotiation) {
        json(CulturaRaizJson)
    }

    install(WebSockets) {
        pingPeriod = 20.seconds
        timeout = 30.seconds
        maxFrameSize = Long.MAX_VALUE
        masking = false
    }

    val connections = ConnectionRegistry()

    routing {
        get("/health") {
            call.respond(mapOf("status" to "ok", "service" to "CulturaRaiz Server"))
        }

        post("/media/upload") {
            val extension = call.request.queryParameters["ext"]
                ?.lowercase()
                ?.filter { it.isLetterOrDigit() }
                ?.take(8)
                ?: "bin"

            val bytes = call.receiveChannel().readRemaining().readBytes()
            if (bytes.isEmpty()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Archivo vacío"))
                return@post
            }

            val fileName = "${UUID.randomUUID()}.$extension"
            File(mediaDirectory, fileName).writeBytes(bytes)

            call.respond(MediaUploadResponse(relativeUrl = "/media/$fileName"))
        }

        staticFiles("/media", mediaDirectory)

        webSocket("/ws") {
            var registeredClient: ClientType? = null

            try {
                for (frame in incoming) {
                    if (frame !is Frame.Text) continue

                    val message = runCatching {
                        CulturaRaizJson.decodeFromString(
                            SocketMessage.serializer(),
                            frame.readText()
                        )
                    }.getOrNull() ?: continue

                    if (message.type == SocketMessageType.REGISTER) {
                        registeredClient = message.sender
                        connections.register(message.sender, this)
                        connections.sendConnectionStatusToMobile()
                        continue
                    }

                    when (message.sender) {
                        ClientType.MOBILE -> {
                            if (
                                message.type == SocketMessageType.CONTENT_SELECTED ||
                                message.type == SocketMessageType.PLAYBACK_COMMAND
                            ) {
                                connections.sendToTv(message)
                            }
                        }

                        ClientType.TV -> {
                            if (message.type == SocketMessageType.PLAYBACK_STATUS) {
                                connections.sendToMobile(message)
                            }
                        }
                    }
                }
            } finally {
                registeredClient?.let { connections.unregister(it, this) }
                connections.sendConnectionStatusToMobile()
            }
        }
    }
}

private fun ensureSampleMedia(mediaDirectory: File) {
    listOf("sample_artesania.jpg", "sample_cultura.mp4").forEach { name ->
        val destination = File(mediaDirectory, name)
        if (destination.exists()) return@forEach

        val input = object {}.javaClass.getResourceAsStream("/media/$name") ?: return@forEach
        input.use { source ->
            destination.outputStream().use { target ->
                source.copyTo(target)
            }
        }
    }
}
