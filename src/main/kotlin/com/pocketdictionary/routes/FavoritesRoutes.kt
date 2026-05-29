package com.pocketdictionary.routes

import com.pocketdictionary.database.FavoritesTable
import com.pocketdictionary.database.WordsTable
import com.pocketdictionary.models.Favorite
import com.pocketdictionary.models.Word
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

fun Routing.favoritesRoutes() {
    get("/favorites/{userId}") {
        val userId = call.parameters["userId"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest)
        val words = transaction {
            (FavoritesTable innerJoin WordsTable)
                .selectAll()
                .where { FavoritesTable.userId eq userId }
                .map {
                    Word(
                        id = it[WordsTable.id],
                        term = it[WordsTable.term],
                        transcription = it[WordsTable.transcription],
                        partOfSpeech = it[WordsTable.partOfSpeech],
                        translation = it[WordsTable.translation],
                        example = it[WordsTable.example],
                        exampleTranslation = it[WordsTable.exampleTranslation]
                    )
                }
        }
        call.respond(words)
    }

    post("/favorites") {
        val favorite = call.receive<Favorite>()
        transaction {
            val existing = FavoritesTable.selectAll()
                .where {
                    (FavoritesTable.userId eq favorite.userId) and
                            (FavoritesTable.wordId eq favorite.wordId)
                }
                .firstOrNull()
            if (existing == null) {
                FavoritesTable.insert {
                    it[userId] = favorite.userId
                    it[wordId] = favorite.wordId
                }
            }
        }
        call.respond(HttpStatusCode.Created)
    }
    get("/favorites/{userId}/{wordId}") {
        val userId = call.parameters["userId"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest)
        val wordId = call.parameters["wordId"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest)
        val exists = transaction {
            FavoritesTable.selectAll()
                .where {
                    (FavoritesTable.userId eq userId) and
                            (FavoritesTable.wordId eq wordId)
                }
                .firstOrNull() != null
        }
        call.respond(mapOf("isFavorite" to exists))
    }

    delete("/favorites/{userId}/{wordId}") {
        val userId = call.parameters["userId"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest)
        val wordId = call.parameters["wordId"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest)
        transaction {
            FavoritesTable.deleteWhere {
                (FavoritesTable.userId eq userId) and (FavoritesTable.wordId eq wordId)
            }
        }
        call.respond(HttpStatusCode.OK)
    }
}