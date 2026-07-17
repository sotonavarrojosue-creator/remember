package com.classnotes.ai.data.remote.dto

data class NvidiaModel(
    val id: String,
    val displayName: String,
    val description: String,
    val contextLength: Int,
    val isFree: Boolean = true
)

/** Respuesta del endpoint OpenAI-compatible `GET v1/models` de NVIDIA NIM. */
data class NvidiaModelsListResponse(
    val data: List<NvidiaModelEntry> = emptyList()
)

data class NvidiaModelEntry(
    val id: String
)

object NvidiaFreeModels {
    val models = listOf(
        NvidiaModel(
            id = "meta/llama-3.1-8b-instruct",
            displayName = "Llama 3.1 8B",
            description = "Rápido y eficiente. Ideal para resúmenes cortos.",
            contextLength = 128000
        ),
        NvidiaModel(
            id = "meta/llama-3.3-70b-instruct",
            displayName = "Llama 3.3 70B",
            description = "Alta calidad. Recomendado para resúmenes detallados.",
            contextLength = 128000
        ),
        NvidiaModel(
            id = "meta/llama-3.2-3b-instruct",
            displayName = "Llama 3.2 3B",
            description = "Ultra rápido. Bueno para transcripciones largas.",
            contextLength = 128000
        ),
        NvidiaModel(
            id = "nvidia/llama-3.3-nemotron-super-49b-v1",
            displayName = "Nemotron Super 49B",
            description = "Llama optimizado por NVIDIA. Excelente para instrucciones.",
            contextLength = 128000
        ),
        NvidiaModel(
            id = "mistralai/mistral-7b-instruct-v0.3",
            displayName = "Mistral 7B",
            description = "Eficiente y rápido. Bueno para español.",
            contextLength = 32000
        ),
        NvidiaModel(
            id = "mistralai/mixtral-8x7b-instruct-v0.1",
            displayName = "Mixtral 8x7B",
            description = "MoE de Mistral. Balance entre velocidad y calidad.",
            contextLength = 32000
        ),
        NvidiaModel(
            id = "qwen/qwen2.5-7b-instruct",
            displayName = "Qwen2.5 7B",
            description = "Versión mejorada de Qwen. Excelente para resúmenes.",
            contextLength = 131072
        ),
        NvidiaModel(
            id = "qwen/qwen2.5-72b-instruct",
            displayName = "Qwen2.5 72B",
            description = "El más potente de Qwen. Alta calidad académica.",
            contextLength = 131072
        ),
        NvidiaModel(
            id = "deepseek-ai/deepseek-r1",
            displayName = "DeepSeek R1",
            description = "Modelo con razonamiento extendido (CoT). Muy preciso.",
            contextLength = 64000
        ),
        NvidiaModel(
            id = "google/gemma-3-27b-it",
            displayName = "Gemma 3 27B",
            description = "Modelo de Google. Alta calidad en síntesis académica.",
            contextLength = 128000
        )
    )

    val default = models.first { it.id == "meta/llama-3.3-70b-instruct" }
}
