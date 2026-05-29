package com.pocketdictionary.models

import kotlinx.serialization.Serializable

@Serializable
data class Word(
    val id: Int,
    val term: String,
    val transcription: String,
    val partOfSpeech: String,
    val translation: String,
    val example: String,
    val exampleTranslation: String
)

@Serializable
data class Favorite(
    val userId: Int,
    val wordId: Int
)

@Serializable
data class SearchHistory(
    val userId: Int,
    val query: String
)