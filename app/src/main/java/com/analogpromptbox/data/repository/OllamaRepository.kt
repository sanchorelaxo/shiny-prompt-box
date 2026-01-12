package com.analogpromptbox.data.repository

import com.analogpromptbox.data.api.*
import com.analogpromptbox.domain.model.ChatMessage
import com.analogpromptbox.domain.model.OllamaModel
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

class OllamaRepository(
    private var baseUrl: String = "http://10.0.2.2:11434"
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(json)
        }
        install(Logging) {
            level = LogLevel.BODY
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 300_000  // 5 minutes for long generations
            connectTimeoutMillis = 10_000
        }
    }
    
    fun updateBaseUrl(url: String) {
        baseUrl = url
    }
    
    // Check connection to Ollama server
    suspend fun checkConnection(): Result<String> = runCatching {
        val response: VersionResponse = client.get("$baseUrl/api/version").body()
        response.version
    }
    
    // GET /api/tags - List available models
    suspend fun listModels(): Result<List<OllamaModel>> = runCatching {
        val response: ModelsResponse = client.get("$baseUrl/api/tags").body()
        response.models.map { modelInfo ->
            OllamaModel(
                name = modelInfo.name,
                displayName = modelInfo.name.substringBefore(":"),
                parameterSize = modelInfo.details?.parameterSize ?: "",
                family = modelInfo.details?.family ?: ""
            )
        }
    }
    
    // POST /api/chat - Streaming chat completion
    fun chatStream(
        model: String,
        messages: List<ChatMessage>,
        options: ModelOptions? = null
    ): Flow<ChatStreamEvent> = flow {
        val apiMessages = messages.map { msg ->
            ApiMessage(
                role = msg.role,
                content = msg.content,
                thinking = msg.thinking
            )
        }
        
        val request = ChatRequest(
            model = model,
            messages = apiMessages,
            stream = true,
            options = options
        )
        
        try {
            client.preparePost("$baseUrl/api/chat") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.execute { response ->
                val channel = response.bodyAsChannel()
                val buffer = StringBuilder()
                
                while (!channel.isClosedForRead) {
                    val byte = channel.readByte()
                    val char = byte.toInt().toChar()
                    
                    if (char == '\n') {
                        val line = buffer.toString().trim()
                        buffer.clear()
                        
                        if (line.isNotEmpty()) {
                            try {
                                val chatResponse = json.decodeFromString<ChatResponse>(line)
                                
                                if (chatResponse.done) {
                                    emit(ChatStreamEvent.Done(
                                        totalDuration = chatResponse.totalDuration,
                                        evalCount = chatResponse.evalCount
                                    ))
                                } else {
                                    chatResponse.message?.content?.let { content ->
                                        emit(ChatStreamEvent.Token(content))
                                    }
                                }
                            } catch (e: Exception) {
                                // Skip malformed JSON lines
                            }
                        }
                    } else {
                        buffer.append(char)
                    }
                }
            }
        } catch (e: Exception) {
            emit(ChatStreamEvent.Error(e.message ?: "Unknown error"))
        }
    }
    
    // POST /api/chat - Non-streaming chat completion
    suspend fun chat(
        model: String,
        messages: List<ChatMessage>,
        options: ModelOptions? = null
    ): Result<ChatMessage> = runCatching {
        val apiMessages = messages.map { msg ->
            ApiMessage(
                role = msg.role,
                content = msg.content,
                thinking = msg.thinking
            )
        }
        
        val request = ChatRequest(
            model = model,
            messages = apiMessages,
            stream = false,
            options = options
        )
        
        val response: ChatResponse = client.post("$baseUrl/api/chat") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
        
        ChatMessage(
            role = response.message?.role ?: "assistant",
            content = response.message?.content ?: "",
            thinking = response.message?.thinking
        )
    }
    
    // POST /api/generate - Simple completion (for suggest next prompt)
    suspend fun generate(
        model: String,
        prompt: String,
        system: String? = null,
        options: ModelOptions? = null
    ): Result<String> = runCatching {
        val request = GenerateRequest(
            model = model,
            prompt = prompt,
            stream = false,
            system = system,
            options = options
        )
        
        val response: GenerateResponse = client.post("$baseUrl/api/generate") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
        
        response.response ?: ""
    }
}

sealed class ChatStreamEvent {
    data class Token(val content: String) : ChatStreamEvent()
    data class Done(val totalDuration: Long?, val evalCount: Int?) : ChatStreamEvent()
    data class Error(val message: String) : ChatStreamEvent()
}
