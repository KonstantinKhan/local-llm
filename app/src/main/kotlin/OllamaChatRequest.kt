package com.khan366kos.app

import kotlinx.serialization.Serializable

@Serializable
data class OllamaChatRequest(
    val model: String,
    val messages: List<Message>,
    val stream: Boolean = true,
    val options: Options? = null
)
