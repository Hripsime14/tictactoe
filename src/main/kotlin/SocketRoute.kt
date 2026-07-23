package com.learning

import com.learning.models.MakeTurn
import com.learning.models.TicTacToeGame
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.channels.consumeEach
import kotlinx.serialization.json.Json

fun Route.socket(game: TicTacToeGame) {
    route("/play") {
        webSocket {
            val player = game.connectPlayers(this)

            if (player == null) {
                close(CloseReason(CloseReason.Codes.CANNOT_ACCEPT, "2 players already connected"))
                return@webSocket
            }

            try {
                incoming.consumeEach { frame ->
                    if (frame is Frame.Text) {
                        val action = extractAction(frame.readText())
                        game.finishTurn(player, action.x, action.y)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                game.disconnectPlayer(player)
            }
        }
    }
}

//private fun extractAction(message: String): MakeTurn {
//    //make_turn#{...}
//    val type = message.substringBefore('#')
//    val body = message.substringAfter('#')
//    return if (type == "make_turn") {
//        Json.decodeFromString(body)
//    } else MakeTurn(-1, -1)
//
//}


private fun extractAction(message: String): MakeTurn {
    //make_turn#{...} or raw JSON {...}
    val trimmed = message.trim()
    val body = when {
        trimmed.startsWith("make_turn#") -> trimmed.substringAfter("make_turn#")
        trimmed.startsWith("{") -> trimmed
        else -> return MakeTurn(-1, -1)
    }
    return try {
        Json.decodeFromString(body)
    } catch (e: Exception) {
        println("Failed to parse turn: '$message' body: '$body' error: ${e.message}")
        MakeTurn(-1, -1)
    }
}