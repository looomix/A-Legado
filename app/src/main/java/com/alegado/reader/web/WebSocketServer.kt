package com.alegado.reader.web

import fi.iki.elonen.NanoWSD
import com.alegado.reader.service.WebService
import com.alegado.reader.web.socket.*

class WebSocketServer(hostname: String, port: Int) : NanoWSD(hostname, port) {

    override fun openWebSocket(handshake: IHTTPSession): WebSocket? {
        WebService.serve()
        return when (handshake.uri) {
            "/bookSourceDebug" -> {
                BookSourceDebugWebSocket(handshake)
            }
            "/rssSourceDebug" -> {
                RssSourceDebugWebSocket(handshake)
            }
            "/searchBook" -> {
                BookSearchWebSocket(handshake)
            }
            else -> null
        }
    }
}
