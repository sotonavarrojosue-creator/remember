package com.classnotes.ai.data.remote

import com.classnotes.ai.data.remote.dto.NvidiaChatRequest
import com.classnotes.ai.data.remote.dto.NvidiaChatResponse
import com.classnotes.ai.data.remote.dto.NvidiaModelsListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface NvidiaApi {

    @POST("v1/chat/completions")
    suspend fun chatCompletion(
        @Body request: NvidiaChatRequest
    ): Response<NvidiaChatResponse>

    @GET("v1/models")
    suspend fun listModels(): Response<NvidiaModelsListResponse>
}
