package com.analogpromptbox.presentation.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.analogpromptbox.presentation.ui.theme.*
import kotlin.math.atan2

// Mechanical keyboard-style button
@Composable
fun AnalogButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    isWide: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val elevation by animateFloatAsState(
        targetValue = if (isPressed) 1f else 4f,
        label = "elevation"
    )
    
    val bgColor = if (enabled) KeycapBlack else KeycapDarkGray
    
    Box(
        modifier = modifier
            .width(if (isWide) 140.dp else 70.dp)
            .height(50.dp)
            .shadow(elevation.dp, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bgColor.copy(alpha = 0.9f),
                        bgColor,
                        bgColor.copy(alpha = 0.7f)
                    )
                )
            )
            .border(1.dp, DarkMetal, RoundedCornerShape(6.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon?.invoke()
            Text(
                text = label,
                color = if (enabled) Color.White else Color.Gray,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                lineHeight = 10.sp
            )
        }
    }
}

// Illuminated toggle button (like YOLO MODE)
@Composable
fun IlluminatedToggle(
    label: String,
    isOn: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onColor: Color = YoloRed,
    offColor: Color = KeycapDarkGray
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isOn) onColor.copy(alpha = 0.3f) else offColor,
        label = "bgColor"
    )
    val textColor by animateColorAsState(
        targetValue = if (isOn) onColor else Color.Gray,
        label = "textColor"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isOn) 0.6f else 0f,
        label = "glow"
    )
    
    Box(
        modifier = modifier
            .width(70.dp)
            .height(50.dp)
            .shadow(if (isOn) 8.dp else 2.dp, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .border(
                width = 2.dp,
                color = if (isOn) onColor else DarkMetal,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onToggle)
            .drawBehind {
                if (isOn) {
                    drawCircle(
                        color = onColor.copy(alpha = glowAlpha),
                        radius = size.maxDimension * 0.8f
                    )
                }
            }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // LED indicator
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isOn) onColor else LedOff)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = textColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                lineHeight = 10.sp
            )
        }
    }
}

// Toggle switch (like MODEL HIGH/LOW)
@Composable
fun ToggleSwitch(
    labelTop: String,
    labelBottom: String,
    isTop: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = labelTop,
            color = if (isTop) DisplayGreen else Color.Gray,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        
        Spacer(modifier = Modifier.height(2.dp))
        
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(DarkMetal)
                .border(1.dp, MetalGray, RoundedCornerShape(4.dp))
                .clickable(onClick = onToggle)
                .padding(2.dp),
            contentAlignment = if (isTop) Alignment.TopCenter else Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp, 14.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(MetalGray, DarkMetal)
                        )
                    )
            )
        }
        
        Spacer(modifier = Modifier.height(2.dp))
        
        Text(
            text = labelBottom,
            color = if (!isTop) DisplayGreen else Color.Gray,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

// Rotary knob (like MODEL SWITCHER)
@Composable
fun RotaryKnob(
    label: String,
    rotation: Float,
    onRotateClockwise: () -> Unit,
    onRotateCounterClockwise: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    var lastAngle by remember { mutableFloatStateOf(0f) }
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(MetalGray, DarkMetal)
                    )
                )
                .border(2.dp, DarkMetal.copy(alpha = 0.5f), CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        val center = Offset(
                            this.size.width / 2f,
                            this.size.height / 2f
                        )
                        val angle = atan2(
                            change.position.y - center.y,
                            change.position.x - center.x
                        ) * (180f / Math.PI.toFloat())
                        
                        val delta = angle - lastAngle
                        if (kotlin.math.abs(delta) > 15) {
                            if (delta > 0 || delta < -180) {
                                onRotateClockwise()
                            } else {
                                onRotateCounterClockwise()
                            }
                            lastAngle = angle
                        }
                    }
                }
                .drawBehind {
                    // Knob indicator line
                    rotate(rotation) {
                        drawLine(
                            color = Color.White,
                            start = Offset(this.size.width / 2, this.size.height * 0.15f),
                            end = Offset(this.size.width / 2, this.size.height * 0.35f),
                            strokeWidth = 3f
                        )
                    }
                    // Grip texture
                    for (i in 0 until 12) {
                        rotate(i * 30f) {
                            drawLine(
                                color = DarkMetal,
                                start = Offset(this.size.width / 2, 4f),
                                end = Offset(this.size.width / 2, 8f),
                                strokeWidth = 2f
                            )
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {}
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = label,
            color = Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
    }
}

// Wide bar button (like SUGGEST NEXT PROMPT)
@Composable
fun WideBarButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val elevation by animateFloatAsState(
        targetValue = if (isPressed) 1f else 3f,
        label = "elevation"
    )
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .shadow(elevation.dp, RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        KeycapDarkGray,
                        KeycapBlack,
                        KeycapDarkGray.copy(alpha = 0.8f)
                    )
                )
            )
            .border(1.dp, DarkMetal, RoundedCornerShape(4.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (enabled) Color.White else Color.Gray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp
        )
    }
}
