package com.analogpromptbox.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.analogpromptbox.data.api.ModelOptions
import com.analogpromptbox.data.repository.ChatStreamEvent
import com.analogpromptbox.data.repository.OllamaRepository
import com.analogpromptbox.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ControlPanelViewModel : ViewModel() {
    
    private val repository = OllamaRepository()
    
    private val _state = MutableStateFlow(ControlPanelState())
    val state: StateFlow<ControlPanelState> = _state.asStateFlow()
    
    private val _streamingResponse = MutableStateFlow("")
    val streamingResponse: StateFlow<String> = _streamingResponse.asStateFlow()
    
    init {
        checkConnection()
    }
    
    // === CONNECTION ===
    
    fun updateOllamaUrl(url: String) {
        _state.update { it.copy(ollamaBaseUrl = url) }
        repository.updateBaseUrl(url)
        checkConnection()
    }
    
    fun checkConnection() {
        viewModelScope.launch {
            repository.checkConnection()
                .onSuccess { version ->
                    _state.update { it.copy(isConnected = true) }
                    loadModels()
                }
                .onFailure {
                    _state.update { it.copy(isConnected = false) }
                }
        }
    }
    
    // === MODEL CONTROLS ===
    
    private fun loadModels() {
        viewModelScope.launch {
            repository.listModels()
                .onSuccess { models ->
                    _state.update { current ->
                        current.copy(
                            modelSwitcher = current.modelSwitcher.copy(
                                availableModels = models,
                                currentIndex = 0
                            ),
                            display = current.display.copy(
                                modelName = models.firstOrNull()?.displayName ?: "No Model"
                            )
                        )
                    }
                }
        }
    }
    
    // MODEL SWITCHER KNOB - rotate clockwise
    fun rotateModelNext() {
        _state.update { current ->
            val newSwitcher = current.modelSwitcher.rotateNext()
            current.copy(
                modelSwitcher = newSwitcher,
                display = current.display.copy(
                    modelName = newSwitcher.currentModel?.displayName ?: "No Model"
                )
            )
        }
    }
    
    // MODEL SWITCHER KNOB - rotate counter-clockwise
    fun rotateModelPrevious() {
        _state.update { current ->
            val newSwitcher = current.modelSwitcher.rotatePrevious()
            current.copy(
                modelSwitcher = newSwitcher,
                display = current.display.copy(
                    modelName = newSwitcher.currentModel?.displayName ?: "No Model"
                )
            )
        }
    }
    
    // MODEL HIGH/LOW TOGGLE
    fun toggleModelCapability() {
        _state.update { current ->
            current.copy(
                modelCapability = if (current.modelCapability == ModelCapability.HIGH) 
                    ModelCapability.LOW else ModelCapability.HIGH
            )
        }
    }
    
    // === YOLO MODE ===
    // Auto-approve all actions without confirmation
    
    fun toggleYoloMode() {
        _state.update { current ->
            current.copy(yoloMode = current.yoloMode.toggle())
        }
    }
    
    // === TASK MODE (Display cycle) ===
    
    fun cycleTaskMode() {
        _state.update { current ->
            val modes = TaskMode.entries
            val currentIndex = modes.indexOf(current.display.taskMode)
            val nextIndex = (currentIndex + 1) % modes.size
            current.copy(
                display = current.display.copy(taskMode = modes[nextIndex])
            )
        }
    }
    
    fun setTaskMode(mode: TaskMode) {
        _state.update { current ->
            current.copy(
                display = current.display.copy(taskMode = mode)
            )
        }
    }
    
    // === CHAT CONTROLS ===
    
    fun updatePrompt(prompt: String) {
        _state.update { it.copy(currentPrompt = prompt) }
    }
    
    // ENTER button - submit prompt
    fun submitPrompt() {
        val currentState = _state.value
        val prompt = currentState.currentPrompt.trim()
        val model = currentState.modelSwitcher.currentModel?.name ?: return
        
        if (prompt.isEmpty() || currentState.isGenerating) return
        
        // Build messages with system prompt for current task mode
        val systemMessage = ChatMessage(
            role = "system",
            content = currentState.display.taskMode.systemPrompt
        )
        
        val userMessage = ChatMessage(role = "user", content = prompt)
        
        val messages = listOf(systemMessage) + currentState.chatHistory + userMessage
        
        _state.update { 
            it.copy(
                isGenerating = true,
                currentPrompt = "",
                chatHistory = it.chatHistory + userMessage,
                display = it.display.copy(progress = 0)
            )
        }
        _streamingResponse.value = ""
        
        viewModelScope.launch {
            val options = ModelOptions(
                temperature = if (currentState.yoloMode.enabled) 0.9f else 0.7f
            )
            
            repository.chatStream(model, messages, options)
                .collect { event ->
                    when (event) {
                        is ChatStreamEvent.Token -> {
                            _streamingResponse.update { it + event.content }
                            // Update progress based on response length (rough estimate)
                            val progress = minOf(95, (_streamingResponse.value.length / 20))
                            _state.update { 
                                it.copy(display = it.display.copy(progress = progress))
                            }
                        }
                        is ChatStreamEvent.Done -> {
                            val response = _streamingResponse.value
                            val assistantMessage = ChatMessage(
                                role = "assistant",
                                content = response
                            )
                            _state.update {
                                it.copy(
                                    isGenerating = false,
                                    lastResponse = response,
                                    chatHistory = it.chatHistory + assistantMessage,
                                    display = it.display.copy(progress = 100)
                                )
                            }
                            
                            // In YOLO mode, auto-accept changes
                            if (currentState.yoloMode.enabled) {
                                acceptChanges()
                            }
                        }
                        is ChatStreamEvent.Error -> {
                            _state.update {
                                it.copy(
                                    isGenerating = false,
                                    display = it.display.copy(
                                        statusMessage = "Error: ${event.message}"
                                    )
                                )
                            }
                        }
                    }
                }
        }
    }
    
    // RETRY button - regenerate last response
    fun retry() {
        val currentState = _state.value
        if (currentState.chatHistory.isEmpty() || currentState.isGenerating) return
        
        // Remove last assistant message if present
        val history = currentState.chatHistory.toMutableList()
        if (history.lastOrNull()?.role == "assistant") {
            history.removeLast()
        }
        
        // Get last user message
        val lastUserMessage = history.lastOrNull { it.role == "user" }?.content ?: return
        
        // Remove it too, we'll re-add it via submitPrompt
        history.removeAll { it == history.lastOrNull { msg -> msg.role == "user" } }
        
        _state.update { 
            it.copy(
                chatHistory = history,
                currentPrompt = lastUserMessage
            )
        }
        
        submitPrompt()
    }
    
    // DISCARD button - discard current response
    fun discard() {
        val currentState = _state.value
        if (currentState.chatHistory.isEmpty()) return
        
        val history = currentState.chatHistory.toMutableList()
        
        // Remove last assistant message
        if (history.lastOrNull()?.role == "assistant") {
            history.removeLast()
        }
        // Remove last user message
        if (history.lastOrNull()?.role == "user") {
            history.removeLast()
        }
        
        _state.update {
            it.copy(
                chatHistory = history,
                lastResponse = "",
                display = it.display.copy(progress = 0)
            )
        }
        _streamingResponse.value = ""
    }
    
    // ACCEPT CHANGES button - accept the generated response
    fun acceptChanges() {
        _state.update {
            it.copy(
                display = it.display.copy(
                    statusMessage = "Changes accepted",
                    progress = 100
                ),
                pendingAction = null
            )
        }
    }
    
    // APPROVE ACTION button - approve pending action
    fun approveAction() {
        val pending = _state.value.pendingAction ?: return
        
        // Execute the pending action
        _state.update {
            it.copy(
                pendingAction = null,
                display = it.display.copy(statusMessage = "Action approved: ${pending.description}")
            )
        }
    }
    
    // OPEN CHAT button - start new chat session
    fun openNewChat() {
        _state.update {
            it.copy(
                chatHistory = emptyList(),
                currentPrompt = "",
                lastResponse = "",
                pendingAction = null,
                display = it.display.copy(progress = 0, statusMessage = "New chat started")
            )
        }
        _streamingResponse.value = ""
    }
    
    // SUGGEST NEXT PROMPT button
    fun suggestNextPrompt() {
        val currentState = _state.value
        val model = currentState.modelSwitcher.currentModel?.name ?: return
        
        if (currentState.isGenerating) return
        
        viewModelScope.launch {
            _state.update { it.copy(isGenerating = true) }
            
            val context = if (currentState.chatHistory.isNotEmpty()) {
                "Based on this conversation:\n" + 
                currentState.chatHistory.takeLast(4).joinToString("\n") { 
                    "${it.role}: ${it.content.take(200)}" 
                }
            } else {
                "For a ${currentState.display.taskMode.displayName} task"
            }
            
            repository.generate(
                model = model,
                prompt = "Suggest a single, concise follow-up prompt for the user. Context: $context\n\nSuggested prompt:",
                system = "You are a prompt suggestion assistant. Provide only the suggested prompt text, nothing else. Keep it under 100 characters.",
                options = ModelOptions(temperature = 0.8f)
            ).onSuccess { suggestion ->
                _state.update { 
                    it.copy(
                        currentPrompt = suggestion.trim().trim('"'),
                        isGenerating = false
                    )
                }
            }.onFailure {
                _state.update { 
                    it.copy(
                        isGenerating = false,
                        display = it.display.copy(statusMessage = "Failed to suggest prompt")
                    )
                }
            }
        }
    }
}
