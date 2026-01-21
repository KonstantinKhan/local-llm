package com.khan366kos.app

import kotlinx.serialization.Serializable

@Serializable
data class ChatResponse(
    val model: String,
    val message: Message,
    val done: Boolean? = null,
)
