package com.pocketdictionary

import com.pocketdictionary.database.DatabaseFactory
import com.pocketdictionary.plugins.configureHTTP
import com.pocketdictionary.plugins.configureRouting
import com.pocketdictionary.plugins.configureSerialization
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    DatabaseFactory.init(environment.config)
    configureHTTP()
    configureSerialization()
    configureRouting()
}
