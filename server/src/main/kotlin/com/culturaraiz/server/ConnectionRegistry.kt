package com.culturaraiz.server

import com.culturaraiz.core.communication.CulturaRaizJson
import com.culturaraiz.core.communication.SocketMessage
import com.culturaraiz.core.communication.SocketMessageType
import com.culturaraiz.core.model.ClientType
import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.websocket.Frame
import java.util.concurrent.atomic.AtomicReference

class ConnectionRegistry {

    private val mobileSession = AtomicReference<DefaultWebSocketServerSession?>(null)
    private val tvSession = AtomicReference<DefaultWebSocketServerSession?>(null)

    fun register(clientType: ClientType, session: DefaultWebSocketServerSession) {
        when (clientType) {
            ClientType.MOBILE -> mobileSession.set(session)
            ClientType.TV -> tvSession.set(session)
        }
    }

    fun unregister(clientType: ClientType, session: DefaultWebSocketServerSession) {
        when (clientType) {
            ClientType.MOBILE -> mobileSession.compareAndSet(session, null)
            ClientType.TV -> tvSession.compareAndSet(session, null)
        }
    }

    suspend fun sendToMobile(message: SocketMessage) {
        mobileSession.get()?.sendMessage(message)
    }

    suspend fun sendToTv(message: SocketMessage) {
        tvSession.get()?.sendMessage(message)
    }

    suspend fun sendConnectionStatusToMobile() {
        val connected = tvSession.get() != null
        sendToMobile(
            SocketMessage(
                type = SocketMessageType.CONNECTION_STATUS,
                sender = ClientType.TV,
                message = if (connected) "TV_CONNECTED" else "TV_DISCONNECTED"
            )
        )
    }

    private suspend fun DefaultWebSocketServerSession.sendMessage(message: SocketMessage) {
        val text = CulturaRaizJson.encodeToString(SocketMessage.serializer(), message)
        send(Frame.Text(text))
    }
}
