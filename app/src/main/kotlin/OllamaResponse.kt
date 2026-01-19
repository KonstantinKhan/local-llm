package com.khan366kos.app

import kotlinx.serialization.Serializable

@Serializable
data class OllamaResponse(
    val model: String,
    val response: String,
)
