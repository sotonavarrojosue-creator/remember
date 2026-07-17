package com.classnotes.ai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NvidiaChatRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Double = 0.3,
    @SerializedName("max_tokens")
    val maxTokens: Int = 2048,
    @SerializedName("top_p")
    val topP: Double = 0.95
)

data class Message(
    val role: String,
    val content: String
)
