package com.analogpromptbox.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.analogpromptbox.domain.model.ModelCapability
import com.analogpromptbox.domain.model.TaskMode
import com.analogpromptbox.presentation.ui.components.*
import com.analogpromptbox.presentation.ui.theme.*
import com.analogpromptbox.presentation.viewmodel.ControlPanelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlPanelScreen(
    viewModel: ControlPanelViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val streamingResponse by viewModel.streamingResponse.collectAsState()
    
    var showSettings by remember { mutableStateOf(false) }
    var showTaskModeSelector by remember { mutableStateOf(false) }
    var showChatOutput by remember { mutableStateOf(false) }
    
    // Calculate knob rotation based on model index
    val knobRotation = remember(state.modelSwitcher.currentIndex) {
        (state.modelSwitcher.currentIndex * 30f) % 360f
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF5A5A5A),
                        Color(0xFF4A4A4A),
                        Color(0xFF3A3A3A)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Settings button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { showSettings = true }) {
                    Text("⚙", fontSize = 20.sp)
                }
            }
            
            // === DISPLAY PANEL ===
            DisplayPanel(
                displayState = state.display,
                isConnected = state.isConnected,
                modifier = Modifier
                    .clickable { showTaskModeSelector = true }
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // === TOP ROW: Accept, Approve, YOLO, Model Switcher, Enter, Open Chat ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // MODEL HIGH/LOW toggle
                ToggleSwitch(
                    labelTop = "HIGH",
                    labelBottom = "LOW",
                    isTop = state.modelCapability == ModelCapability.HIGH,
                    onToggle = { viewModel.toggleModelCapability() }
                )
                
                // ACCEPT CHANGES
                AnalogButton(
                    label = "ACCEPT\nCHANGES",
                    onClick = { viewModel.acceptChanges() },
                    icon = { Text("✓", color = Color.White, fontSize = 14.sp) },
                    enabled = state.lastResponse.isNotEmpty()
                )
                
                // APPROVE ACTION
                AnalogButton(
                    label = "APPROVE\nACTION",
                    onClick = { viewModel.approveAction() },
                    icon = { Text("👍", fontSize = 12.sp) },
                    enabled = state.pendingAction != null
                )
                
                // YOLO MODE
                IlluminatedToggle(
                    label = "YOLO\nMODE",
                    isOn = state.yoloMode.enabled,
                    onToggle = { viewModel.toggleYoloMode() },
                    onColor = YoloRed
                )
                
                // MODEL SWITCHER knob
                RotaryKnob(
                    label = "MODEL\nSWITCHER",
                    rotation = knobRotation,
                    onRotateClockwise = { viewModel.rotateModelNext() },
                    onRotateCounterClockwise = { viewModel.rotateModelPrevious() }
                )
                
                // ENTER
                AnalogButton(
                    label = "ENTER",
                    onClick = { viewModel.submitPrompt() },
                    enabled = state.currentPrompt.isNotEmpty() && !state.isGenerating
                )
                
                // OPEN CHAT
                AnalogButton(
                    label = "OPEN\nCHAT",
                    onClick = { 
                        viewModel.openNewChat()
                        showChatOutput = true
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // === MIDDLE ROW: Discard, Retry, Mic, Suggest Next Prompt ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // DISCARD
                AnalogButton(
                    label = "DISCARD",
                    onClick = { viewModel.discard() },
                    enabled = state.chatHistory.isNotEmpty()
                )
                
                // RETRY
                AnalogButton(
                    label = "RETRY",
                    onClick = { viewModel.retry() },
                    enabled = state.chatHistory.any { it.role == "assistant" }
                )
                
                // MIC button
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(KeycapBlack)
                        .border(1.dp, DarkMetal, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎤", fontSize = 20.sp)
                }
                
                // SUGGEST NEXT PROMPT (wide bar)
                WideBarButton(
                    label = "SUGGEST NEXT PROMPT",
                    onClick = { viewModel.suggestNextPrompt() },
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    enabled = !state.isGenerating
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // === PROMPT INPUT ===
            OutlinedTextField(
                value = state.currentPrompt,
                onValueChange = { viewModel.updatePrompt(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                placeholder = { 
                    Text(
                        "Enter your prompt...",
                        color = Color.Gray,
                        fontFamily = FontFamily.Monospace
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = DisplayGreen,
                    unfocusedTextColor = DisplayGreen,
                    focusedBorderColor = DisplayGreen,
                    unfocusedBorderColor = DarkMetal,
                    focusedContainerColor = Color(0xFF1A1A1A),
                    unfocusedContainerColor = Color(0xFF1A1A1A)
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // === RESPONSE OUTPUT (collapsible) ===
            if (showChatOutput || streamingResponse.isNotEmpty() || state.lastResponse.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1A1A1A)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "OUTPUT",
                                color = DisplayGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "✕",
                                color = Color.Gray,
                                fontSize = 14.sp,
                                modifier = Modifier.clickable { showChatOutput = false }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val displayText = if (state.isGenerating) streamingResponse else state.lastResponse
                        
                        Text(
                            text = displayText.ifEmpty { "Waiting for response..." },
                            color = if (displayText.isEmpty()) Color.Gray else DisplayGreen,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            }
        }
        
        // Loading indicator
        if (state.isGenerating) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp),
                color = DisplayGreen
            )
        }
    }
    
    // Settings dialog
    if (showSettings) {
        SettingsDialog(
            currentUrl = state.ollamaBaseUrl,
            onUrlChange = { viewModel.updateOllamaUrl(it) },
            onDismiss = { showSettings = false }
        )
    }
    
    // Task mode selector
    if (showTaskModeSelector) {
        TaskModeDialog(
            currentMode = state.display.taskMode,
            onModeSelected = { 
                viewModel.setTaskMode(it)
                showTaskModeSelector = false
            },
            onDismiss = { showTaskModeSelector = false }
        )
    }
}

@Composable
fun SettingsDialog(
    currentUrl: String,
    onUrlChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var url by remember { mutableStateOf(currentUrl) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ollama Settings", color = DisplayGreen) },
        text = {
            Column {
                Text("Server URL:", color = Color.White, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DisplayGreen,
                        unfocusedTextColor = DisplayGreen
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "For emulator: http://10.0.2.2:11434\nFor device: http://<your-ip>:11434",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onUrlChange(url)
                onDismiss()
            }) {
                Text("Save", color = DisplayGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        },
        containerColor = KeycapBlack
    )
}

@Composable
fun TaskModeDialog(
    currentMode: TaskMode,
    onModeSelected: (TaskMode) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Task Mode", color = DisplayGreen) },
        text = {
            Column {
                TaskMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onModeSelected(mode) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(
                                    if (mode == currentMode) DisplayGreen else Color.Gray
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = mode.displayName,
                            color = if (mode == currentMode) DisplayGreen else Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        },
        containerColor = KeycapBlack
    )
}
