package com.khan366kos.app

import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val role: String,
    val content: String,
)
