# Analog Prompt Box

An Android app that reproduces a retro analog hardware interface for interacting with Ollama LLM.

## Reference Images

**Original Hardware Interface:**

![Analog Prompt Box Interface](./prompt_analog_box.jpeg)

**Android App Implementation:**

![Android App Screenshot](./prompt_analog_box_android.jpeg)

## Architecture

### UI → Middle-Tier → Ollama API Mapping

```
┌─────────────────────────────────────────────────────────────────┐
│                         UI LAYER                                 │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐           │
│  │ Display  │ │ Buttons  │ │ Toggles  │ │  Knobs   │           │
│  └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘           │
└───────┼────────────┼────────────┼────────────┼──────────────────┘
        │            │            │            │
        ▼            ▼            ▼            ▼
┌─────────────────────────────────────────────────────────────────┐
│                    MIDDLE-TIER (State)                          │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐ │
│  │DisplayState │  │YoloModeState│  │ModelSwitcherState       │ │
│  │ - taskMode  │  │ - enabled   │  │ - availableModels       │ │
│  │ - progress  │  └─────────────┘  │ - currentIndex          │ │
│  │ - modelName │                   └─────────────────────────┘ │
│  └─────────────┘  ┌─────────────┐  ┌─────────────────────────┐ │
│                   │ChatMessage  │  │ControlPanelState        │ │
│                   │ - role      │  │ (aggregates all)        │ │
│                   │ - content   │  └─────────────────────────┘ │
│                   └─────────────┘                               │
└─────────────────────────────────────────────────────────────────┘
        │
        ▼
┌─────────────────────────────────────────────────────────────────┐
│                    OLLAMA API LAYER                             │
│  POST /api/chat    - Chat completions (streaming)               │
│  POST /api/generate - Simple completions (suggest prompt)       │
│  GET  /api/tags    - List available models                      │
│  GET  /api/version - Check connection                           │
└─────────────────────────────────────────────────────────────────┘
```

## Control Mappings

| UI Control | Middle-Tier State | Ollama API Effect |
|------------|-------------------|-------------------|
| **Display** | `DisplayState` | Shows task mode, progress, model name |
| **MODEL HIGH/LOW** | `ModelCapability` | Filters model list by size |
| **MODEL SWITCHER** (knob) | `ModelSwitcherState` | Sets `model` param in requests |
| **YOLO MODE** | `YoloModeState` | Auto-accepts responses, higher temperature |
| **ENTER** | Triggers `submitPrompt()` | `POST /api/chat` with messages |
| **ACCEPT CHANGES** | Clears pending | Confirms response acceptance |
| **APPROVE ACTION** | Clears `pendingAction` | Approves tool execution |
| **DISCARD** | Removes last exchange | No API call |
| **RETRY** | Re-submits last prompt | `POST /api/chat` again |
| **OPEN CHAT** | Clears `chatHistory` | Starts fresh session |
| **SUGGEST NEXT PROMPT** | Updates `currentPrompt` | `POST /api/generate` |
| **MIC** | (placeholder) | Voice input → prompt |

## YOLO Mode Explained

**YOLO = "You Only Live Once"** - In AI assistant context, this means:
- Auto-approve all generated responses without review
- Auto-accept code changes immediately
- Skip confirmation dialogs for actions
- Higher temperature (0.9) for more creative/risky outputs
- Essentially: "Trust the AI completely, no guardrails"

⚠️ Use with caution - the AI will execute without human verification.

## Task Modes

Each mode sets a different system prompt:

- **CODE REFACTOR** - Improve code readability/performance
- **CODE REVIEW** - Find bugs and security issues
- **DOCUMENTATION** - Generate docs for code
- **DEBUG** - Help identify and fix bugs
- **EXPLAIN** - Break down complex code
- **OPTIMIZE** - Performance optimization
- **TEST GENERATION** - Write unit tests
- **GENERAL CHAT** - Open-ended assistant

## Setup

### Prerequisites
- Android Studio Hedgehog or newer
- Ollama running on your machine
- For emulator: Ollama accessible at `http://10.0.2.2:11434`
- For physical device: Ollama accessible at `http://<your-ip>:11434`

### Running Ollama
```bash
# Start Ollama server
ollama serve

# Pull a model (in another terminal)
ollama pull llama3.2
```

### Building
```bash
cd analog-prompt-box
./gradlew assembleDebug
```

### Configuration
Tap the ⚙️ icon to change the Ollama server URL.

## Project Structure

```
app/src/main/java/com/analogpromptbox/
├── MainActivity.kt
├── data/
│   ├── api/
│   │   └── OllamaApi.kt          # API data models
│   └── repository/
│       └── OllamaRepository.kt   # HTTP client & streaming
├── domain/
│   └── model/
│       └── ControlState.kt       # Middle-tier state objects
└── presentation/
    ├── ui/
    │   ├── components/
    │   │   ├── AnalogControls.kt # Buttons, knobs, toggles
    │   │   └── DisplayPanel.kt   # LCD display
    │   ├── screens/
    │   │   └── ControlPanelScreen.kt
    │   └── theme/
    │       └── Theme.kt
    └── viewmodel/
        └── ControlPanelViewModel.kt
```

## License

MIT
