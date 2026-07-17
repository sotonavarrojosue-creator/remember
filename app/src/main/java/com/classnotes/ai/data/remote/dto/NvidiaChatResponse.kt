package com.classnotes.ai.data.remote.dto

data class NvidiaChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: ResponseMessage
)

data class ResponseMessage(
    val content: String
)
