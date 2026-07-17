package com.classnotes.ai.data.repository

import com.classnotes.ai.data.remote.NvidiaApi
import com.classnotes.ai.data.remote.dto.Message
import com.classnotes.ai.data.remote.dto.NvidiaChatRequest
import com.classnotes.ai.data.remote.dto.NvidiaFreeModels
import com.classnotes.ai.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NvidiaRepository @Inject constructor(
    private val nvidiaApi: NvidiaApi
) {
    suspend fun generateSummary(
        materia: String,
        profesor: String,
        fecha: String,
        duracion: String,
        transcripcion: String,
        modelId: String = NvidiaFreeModels.default.id
    ): Resource<String> {
        return try {
            val transcripcionTruncada = if (transcripcion.length > 12000) {
                transcripcion.take(12000) + "\n[Transcripción truncada por longitud]"
            } else transcripcion

            val prompt = buildPrompt(materia, profesor, fecha, duracion, transcripcionTruncada)
            val request = NvidiaChatRequest(
                model = modelId,
                messages = listOf(Message(role = "user", content = prompt))
            )
            val response = nvidiaApi.chatCompletion(request)

            if (response.isSuccessful) {
                val content = response.body()?.choices?.firstOrNull()?.message?.content
                    ?: return Resource.Error("Respuesta vacía de la API")
                Resource.Success(content)
            } else {
                val errorCode = response.code()
                val errorMessage = when (errorCode) {
                    401 -> "API Key inválida o expirada. Verificá tu clave en Configuración."
                    403 -> "Acceso denegado. Tu API Key no tiene permisos para este modelo."
                    429 -> "Demasiadas solicitudes. Esperá un momento e intentá de nuevo."
                    in 500..599 -> "Error del servidor NVIDIA ($errorCode). Intentá más tarde."
                    else -> "Error API: $errorCode ${response.message()}"
                }
                Resource.Error(errorMessage)
            }
        } catch (e: java.net.SocketTimeoutException) {
            Resource.Error("Tiempo de espera agotado. Verificá tu conexión a internet.")
        } catch (e: java.net.UnknownHostException) {
            Resource.Error("Sin conexión a internet. Verificá tu red.")
        } catch (e: java.io.IOException) {
            Resource.Error("Error de red: ${e.localizedMessage ?: "Error desconocido"}")
        } catch (e: Exception) {
            Resource.Error("Error inesperado: ${e.localizedMessage ?: "Error desconocido"}")
        }
    }

    /**
     * Trae los IDs de modelos disponibles desde `GET v1/models`.
     * Se usa para filtrar la lista curada y ocultar los que NVIDIA discontinúe.
     */
    suspend fun fetchAvailableModelIds(): Resource<List<String>> {
        return try {
            val response = nvidiaApi.listModels()
            if (response.isSuccessful) {
                val ids = response.body()?.data?.map { it.id }.orEmpty()
                if (ids.isEmpty()) {
                    Resource.Error("La API no devolvió modelos disponibles")
                } else {
                    Resource.Success(ids)
                }
            } else {
                val errorCode = response.code()
                val errorMessage = when (errorCode) {
                    401 -> "API Key inválida o expirada. Verificá tu clave en Configuración."
                    403 -> "Acceso denegado. Tu API Key no tiene permisos."
                    429 -> "Demasiadas solicitudes. Esperá un momento e intentá de nuevo."
                    in 500..599 -> "Error del servidor NVIDIA ($errorCode). Intentá más tarde."
                    else -> "Error API: $errorCode ${response.message()}"
                }
                Resource.Error(errorMessage)
            }
        } catch (e: java.net.SocketTimeoutException) {
            Resource.Error("Tiempo de espera agotado. Verificá tu conexión a internet.")
        } catch (e: java.net.UnknownHostException) {
            Resource.Error("Sin conexión a internet. Verificá tu red.")
        } catch (e: java.io.IOException) {
            Resource.Error("Error de red: ${e.localizedMessage ?: "Error desconocido"}")
        } catch (e: Exception) {
            Resource.Error("Error inesperado: ${e.localizedMessage ?: "Error desconocido"}")
        }
    }

    private fun buildPrompt(
        materia: String,
        profesor: String,
        fecha: String,
        duracion: String,
        transcripcion: String
    ): String {
        return """
Eres un asistente académico especializado en tomar notas de clases de secundaria.

Procesá la siguiente transcripción de una clase y generá un resumen en formato Markdown.

INSTRUCCIONES:
1. Identificá el tema principal y los subtemas
2. Extraé los conceptos más importantes
3. Destacá fórmulas, fechas, nombres o datos numéricos
4. Usá esta estructura OBLIGATORIAMENTE:

---
tags: [clase, ${materia.lowercase().replace(" ", "-")}]
date: $fecha
---

# [Título del Tema Principal]

**Materia:** $materia
**Profesor/a:** $profesor
**Fecha:** $fecha
**Duración:** $duracion

---

## 📌 Resumen General
[2-3 oraciones resumiendo el tema]

## 🔑 Conceptos Clave
- **[Concepto 1]**: [Definición breve]
- **[Concepto 2]**: [Definición breve]

## 📐 Fórmulas y Datos Importantes
| Fórmula | Descripción |
|---------|-------------|
| `fórmula` | qué calcula |

## 📝 Notas del Profesor
[Menciones importantes del docente]

## ❓ Posibles Preguntas de Examen
- [Pregunta 1 basada en el contenido]
- [Pregunta 2]

---
*Generado con ClassNotes AI*

Devolvé ÚNICAMENTE el markdown, sin texto adicional antes ni después.

Transcripción:
$transcripcion
        """.trimIndent()
    }
}
