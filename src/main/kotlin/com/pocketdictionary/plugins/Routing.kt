package com.pocketdictionary.plugins

import com.pocketdictionary.routes.authRoutes
import com.pocketdictionary.routes.favoritesRoutes
import com.pocketdictionary.routes.searchHistoryRoutes
import com.pocketdictionary.routes.wordsRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        authRoutes()
        wordsRoutes()
        favoritesRoutes()
        searchHistoryRoutes()
    }
}