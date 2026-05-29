package com.pocketdictionary.database

import org.jetbrains.exposed.sql.Table

object WordsTable : Table("words") {
    val id = integer("id").autoIncrement()
    val term = varchar("term", 255)
    val transcription = varchar("transcription", 255)
    val partOfSpeech = varchar("part_of_speech", 100)
    val translation = varchar("translation", 255)
    val example = text("example")
    val exampleTranslation = text("example_translation")
    override val primaryKey = PrimaryKey(id)
}

object FavoritesTable : Table("favorites") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id)
    val wordId = integer("word_id").references(WordsTable.id)
    override val primaryKey = PrimaryKey(id)
}

object SearchHistoryTable : Table("search_history") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id)
    val query = varchar("query", 255)
    override val primaryKey = PrimaryKey(id)
}

object Users : Table("users") {
    val id = integer("id").autoIncrement()
    val login = varchar("login", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    override val primaryKey = PrimaryKey(id)
}