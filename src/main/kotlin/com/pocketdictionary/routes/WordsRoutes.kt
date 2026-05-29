package com.pocketdictionary.routes

import com.pocketdictionary.database.WordsTable
import com.pocketdictionary.models.Word
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

fun Routing.wordsRoutes() {
    get("/words") {
        val query = call.request.queryParameters["query"] ?: ""
        val words = transaction {
            WordsTable.selectAll()
                .where { WordsTable.term.lowerCase() like "%${query.lowercase()}%" }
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

    get("/words/{id}") {
        val id = call.parameters["id"]?.toIntOrNull()
            ?: return@get call.respond(HttpStatusCode.BadRequest)
        val word = transaction {
            WordsTable.selectAll()
                .where { WordsTable.id eq id }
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
                }.singleOrNull()
        }
        if (word == null) call.respond(HttpStatusCode.NotFound)
        else call.respond(word)
    }
}