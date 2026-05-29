package com.pocketdictionary.routes

import com.pocketdictionary.database.SearchHistoryTable
import com.pocketdictionary.models.SearchHistory
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

fun Routing.searchHistoryRoutes() {
    get("/history/{userId}") {
        val userId = call.parameters["userId"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest)
        val history = transaction {
            SearchHistoryTable.selectAll()
                .where { SearchHistoryTable.userId eq userId }
                .orderBy(SearchHistoryTable.id, SortOrder.DESC)
                .limit(10)
                .map {
                    SearchHistory(
                        userId = it[SearchHistoryTable.userId],
                        query = it[SearchHistoryTable.query]
                    )
                }
        }
        call.respond(history)
    }

    post("/history") {
        val item = call.receive<SearchHistory>()
        transaction {
            SearchHistoryTable.insert {
                it[userId] = item.userId
                it[query] = item.query
            }
        }
        call.respond(HttpStatusCode.Created)
    }

    delete("/history/{userId}") {
        val userId = call.parameters["userId"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest)
        transaction {
            SearchHistoryTable.deleteWhere { SearchHistoryTable.userId eq userId }
        }
        call.respond(HttpStatusCode.OK)
    }
}