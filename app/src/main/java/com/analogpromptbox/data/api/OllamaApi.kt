package com.analogpromptbox.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Ollama API data models based on https://github.com/ollama/ollama/blob/main/docs/api.md
 */

// POST /api/chat - Generate chat completion
@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ApiMessage>,
    val stream: Boolean = true,
    val options: ModelOptions? = null,
    @SerialName("keep_alive") val keepAlive: String? = null,
    val format: String? = null  // "json" for JSON mode
)

@Serializable
data class ApiMessage(
    val role: String,  // "system", "user", "assistant", "tool"
    val content: String,
    val images: List<String>? = null,  // base64 encoded
    val thinking: String? = null
)

@Serializable
data class ModelOptions(
    val temperature: Float? = null,
    @SerialName("top_p") val topP: Float? = null,
    @SerialName("top_k") val topK: Int? = null,
    @SerialName("num_predict") val numPredict: Int? = null,
    val seed: Int? = null,
    @SerialName("num_ctx") val numCtx: Int? = null
)

@Serializable
data class ChatResponse(
    val model: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    val message: ApiMessage? = null,
    val done: Boolean = false,
    @SerialName("done_reason") val doneReason: String? = null,
    @SerialName("total_duration") val totalDuration: Long? = null,
    @SerialName("load_duration") val loadDuration: Long? = null,
    @SerialName("prompt_eval_count") val promptEvalCount: Int? = null,
    @SerialName("prompt_eval_duration") val promptEvalDuration: Long? = null,
    @SerialName("eval_count") val evalCount: Int? = null,
    @SerialName("eval_duration") val evalDuration: Long? = null
)

// POST /api/generate - Generate completion (non-chat)
@Serializable
data class GenerateRequest(
    val model: String,
    val prompt: String,
    val stream: Boolean = true,
    val system: String? = null,
    val options: ModelOptions? = null,
    @SerialName("keep_alive") val keepAlive: String? = null,
    val format: String? = null,
    val raw: Boolean? = null
)

@Serializable
data class GenerateResponse(
    val model: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    val response: String? = null,
    val done: Boolean = false,
    @SerialName("done_reason") val doneReason: String? = null,
    val context: List<Int>? = null,
    @SerialName("total_duration") val totalDuration: Long? = null,
    @SerialName("load_duration") val loadDuration: Long? = null,
    @SerialName("prompt_eval_count") val promptEvalCount: Int? = null,
    @SerialName("eval_count") val evalCount: Int? = null,
    @SerialName("eval_duration") val evalDuration: Long? = null
)

// GET /api/tags - List local models
@Serializable
data class ModelsResponse(
    val models: List<ModelInfo>
)

@Serializable
data class ModelInfo(
    val name: String,
    val model: String? = null,
    @SerialName("modified_at") val modifiedAt: String? = null,
    val size: Long? = null,
    val digest: String? = null,
    val details: ModelDetails? = null
)

@Serializable
data class ModelDetails(
    @SerialName("parent_model") val parentModel: String? = null,
    val format: String? = null,
    val family: String? = null,
    val families: List<String>? = null,
    @SerialName("parameter_size") val parameterSize: String? = null,
    @SerialName("quantization_level") val quantizationLevel: String? = null
)

// GET /api/ps - List running models
@Serializable
data class RunningModelsResponse(
    val models: List<RunningModel>
)

@Serializable
data class RunningModel(
    val name: String,
    val model: String? = null,
    val size: Long? = null,
    val digest: String? = null,
    @SerialName("expires_at") val expiresAt: String? = null
)

// GET /api/version
@Serializable
data class VersionResponse(
    val version: String
)
