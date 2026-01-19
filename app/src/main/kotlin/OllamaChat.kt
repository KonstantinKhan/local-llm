package com.khan366kos.app

import kotlinx.serialization.Serializable

@Serializable
data class OllamaChat(
    val model: String,
    val messages: List<Message>,
    val stream: Boolean = false,
)
