package com.pocketdictionary.routes

import com.pocketdictionary.database.Users
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt

@Serializable
data class AuthRequest(val login: String, val password: String)

@Serializable
data class AuthResponse(val token: String, val userId: Int)

fun Routing.authRoutes() {
    route("/auth") {
        post("/register") {
            val request = call.receive<AuthRequest>()
            val result = transaction {
                val existing = Users.selectAll()
                    .where { Users.login eq request.login }
                    .firstOrNull()
                if (existing != null) return@transaction null
                val hash = BCrypt.hashpw(request.password, BCrypt.gensalt())
                val id = Users.insert {
                    it[login] = request.login
                    it[passwordHash] = hash
                } get Users.id
                AuthResponse(token = "token_$id", userId = id)
            }
            if (result == null) {
                call.respond(HttpStatusCode.Conflict, "Пользователь уже существует")
            } else {
                call.respond(result)
            }
        }

        post("/login") {
            val request = call.receive<AuthRequest>()
            val result = transaction {
                val user = Users.selectAll()
                    .where { Users.login eq request.login }
                    .firstOrNull() ?: return@transaction null
                if (!BCrypt.checkpw(request.password, user[Users.passwordHash])) return@transaction null
                AuthResponse(token = "token_${user[Users.id]}", userId = user[Users.id])
            }
            if (result == null) {
                call.respond(HttpStatusCode.Unauthorized, "Неверный логин или пароль")
            } else {
                call.respond(result)
            }
        }
    }
}