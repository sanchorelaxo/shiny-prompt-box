package com.analogpromptbox.domain.model

import kotlinx.serialization.Serializable

/**
 * Middle-tier abstractions for UI controls that maintain state
 * and map to Ollama API parameters
 */

// Task modes available on the display
enum class TaskMode(val displayName: String, val systemPrompt: String) {
    CODE_REFACTOR("CODE REFACTOR", "You are a code refactoring assistant. Analyze code and suggest improvements for readability, performance, and maintainability."),
    CODE_REVIEW("CODE REVIEW", "You are a code reviewer. Analyze code for bugs, security issues, and best practices."),
    DOCUMENTATION("DOCUMENTATION", "You are a documentation writer. Generate clear, comprehensive documentation for code."),
    DEBUG("DEBUG", "You are a debugging assistant. Help identify and fix bugs in code."),
    EXPLAIN("EXPLAIN", "You are a code explainer. Break down complex code into understandable explanations."),
    OPTIMIZE("OPTIMIZE", "You are a performance optimizer. Analyze code for performance bottlenecks and suggest optimizations."),
    TEST_GENERATION("TEST GENERATION", "You are a test writer. Generate comprehensive unit tests for the provided code."),
    GENERAL_CHAT("GENERAL CHAT", "You are a helpful AI assistant.")
}

// Model capability level controlled by HIGH/LOW toggle
enum class ModelCapability {
    HIGH,  // Use larger/more capable model variant
    LOW    // Use smaller/faster model variant
}

// Represents the rotary knob position for model selection
data class ModelSwitcherState(
    val availableModels: List<OllamaModel> = emptyList(),
    val currentIndex: Int = 0
) {
    val currentModel: OllamaModel?
        get() = availableModels.getOrNull(currentIndex)
    
    fun rotateNext(): ModelSwitcherState {
        if (availableModels.isEmpty()) return this
        return copy(currentIndex = (currentIndex + 1) % availableModels.size)
    }
    
    fun rotatePrevious(): ModelSwitcherState {
        if (availableModels.isEmpty()) return this
        return copy(currentIndex = if (currentIndex == 0) availableModels.size - 1 else currentIndex - 1)
    }
}

@Serializable
data class OllamaModel(
    val name: String,
    val displayName: String = name.substringBefore(":"),
    val parameterSize: String = "",
    val family: String = ""
) {
    // Determine if this is a "high" or "low" capability variant
    fun matchesCapability(capability: ModelCapability): Boolean {
        val sizeIndicator = parameterSize.lowercase()
        return when (capability) {
            ModelCapability.HIGH -> sizeIndicator.contains("70b") || 
                                   sizeIndicator.contains("34b") ||
                                   sizeIndicator.contains("13b") ||
                                   sizeIndicator.contains("8b")
            ModelCapability.LOW -> sizeIndicator.contains("7b") ||
                                  sizeIndicator.contains("3b") ||
                                  sizeIndicator.contains("1b") ||
                                  sizeIndicator.isEmpty()
        }
    }
}

// YOLO Mode: Auto-approve all actions without user confirmation
// When enabled, the system will:
// - Automatically accept all generated changes
// - Auto-approve any tool/action executions
// - Skip confirmation dialogs
// - Essentially "trust the AI completely"
data class YoloModeState(
    val enabled: Boolean = false
) {
    fun toggle() = copy(enabled = !enabled)
}

// Display state showing current task progress and model info
data class DisplayState(
    val taskMode: TaskMode = TaskMode.CODE_REFACTOR,
    val progress: Int = 0,  // 0-100
    val modelName: String = "",
    val subscriptionPercent: Int = 100,  // Token budget remaining
    val statusMessage: String = ""
)

// Chat message for conversation history
@Serializable
data class ChatMessage(
    val role: String,  // "system", "user", "assistant"
    val content: String,
    val thinking: String? = null
)

// Pending action that requires approval (unless YOLO mode)
data class PendingAction(
    val id: String,
    val description: String,
    val actionType: ActionType,
    val payload: String
)

enum class ActionType {
    CODE_CHANGE,
    FILE_OPERATION,
    COMMAND_EXECUTION,
    API_CALL
}

// Main control panel state - aggregates all control states
data class ControlPanelState(
    val modelCapability: ModelCapability = ModelCapability.HIGH,
    val modelSwitcher: ModelSwitcherState = ModelSwitcherState(),
    val yoloMode: YoloModeState = YoloModeState(),
    val display: DisplayState = DisplayState(),
    val chatHistory: List<ChatMessage> = emptyList(),
    val currentPrompt: String = "",
    val pendingAction: PendingAction? = null,
    val lastResponse: String = "",
    val isGenerating: Boolean = false,
    val isConnected: Boolean = false,
    val ollamaBaseUrl: String = "http://10.0.2.2:11434"  // Android emulator localhost
)
