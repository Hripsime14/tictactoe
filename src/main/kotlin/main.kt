package com.learning

import com.learning.models.TicTacToeGame
import com.learning.plugins.configureRouting
import com.learning.plugins.configureSerialization
import com.learning.plugins.configureWebsockets
import io.ktor.server.engine.*
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

@Suppress("unused")
fun Application.module() {
    val game = TicTacToeGame()
    configureWebsockets()
    configureSerialization()
    configureRouting(game)
}