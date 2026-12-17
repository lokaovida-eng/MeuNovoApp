package com.meunovoapp.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meunovoapp.app.audio.RadioMode
import com.meunovoapp.app.model.MainState
import com.meunovoapp.app.ui.theme.*

@Composable
fun AppHeader(
    state: MainState
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(TacticalGreen.copy(alpha = 0.35f), TacticalSurface)
                        )
                    )
                    .border(1.5.dp, TacticalGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Radio,
                    contentDescription = "Ícone do Rádio",
                    tint = TacticalGreen,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "RÁDIO PTT NEXTEL",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Walkie-Talkie Tático Pro",
                    color = NeonTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        val statusColor = if (state.isPttPressed) TacticalCrimson else if (state.isReceivingAudio) TacticalGreen else TacticalAmber
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(statusColor.copy(alpha = 0.15f))
                .border(
                    1.dp,
                    statusColor.copy(alpha = 0.8f),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isPttPressed) "TRANSMITINDO"
                    else if (state.isReceivingAudio) "RECEBENDO"
                    else "SINTONIZADO",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * High-fidelity iPhone-style Pill Toggle Switch for Radio Modes (Wi-Fi Local vs Internet Global)
 */
@Composable
fun RadioModeSelector(
    currentMode: RadioMode,
    onModeSelected: (RadioMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isWifiSelected = currentMode == RadioMode.WIFI_LOCAL

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = TacticalSurface),
        border = BorderStroke(1.dp, TacticalBorder),
        shape = RoundedCornerShape(26.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(TacticalBackground)
        ) {
            val totalWidth = maxWidth
            val halfWidth = totalWidth / 2

            val thumbOffset by animateDpAsState(
                targetValue = if (isWifiSelected) 0.dp else halfWidth,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "thumbOffset"
            )

            val activeColor = if (isWifiSelected) TacticalGreen else TacticalOrange

            // Sliding iPhone Thumb Container
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(halfWidth)
                    .fillMaxHeight()
                    .padding(2.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                activeColor.copy(alpha = 0.35f),
                                TacticalSurfaceCard
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        activeColor,
                        RoundedCornerShape(20.dp)
                    )
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Wi-Fi Local Option
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            if (!isWifiSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onModeSelected(RadioMode.WIFI_LOCAL)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = "Wi-Fi Local",
                            tint = if (isWifiSelected) TacticalGreen else NeonTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WI-FI LOCAL",
                            color = if (isWifiSelected) Color.White else NeonTextMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isWifiSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                        )
                    }
                }

                // Internet Global Option
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            if (isWifiSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onModeSelected(RadioMode.INTERNET_GLOBAL)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "Internet Global",
                            tint = if (!isWifiSelected) TacticalOrange else NeonTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "INTERNET GLOBAL",
                            color = if (!isWifiSelected) Color.White else NeonTextMuted,
                            fontSize = 11.sp,
                            fontWeight = if (!isWifiSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RadioAudioVisualizer(
    audioLevel: Float,
    isListeningOrTransmitting: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(24.dp)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val barCount = 9
        val infiniteTransition = rememberInfiniteTransition(label = "WaveAnim")

        for (i in 0 until barCount) {
            val animPhase by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(350 + i * 80, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "barPhase"
            )

            val baseHeight = if (isListeningOrTransmitting) {
                (audioLevel * (0.4f + (i % 4) * 0.2f) + animPhase * 0.45f).coerceIn(0.15f, 1f)
            } else {
                0.15f
            }

            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .fillMaxHeight(baseHeight)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (isListeningOrTransmitting) {
                            if (i % 2 == 0) TacticalGreen else TacticalCrimson
                        } else {
                            TacticalBorder
                        }
                    )
            )
        }
    }
}

@Composable
fun RadioPttCard(
    state: MainState,
    onPttPressChange: (Boolean) -> Unit,
    onNextChannelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isTransmitting = state.isPttPressed
    val isReceiving = state.isReceivingAudio
    val mainColor = if (isTransmitting) TacticalCrimson else if (isReceiving) TacticalGreen else TacticalOrange

    val infiniteTransition = rememberInfiniteTransition(label = "PttPulse")
    val pttScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isTransmitting) 1.12f else if (isReceiving) 1.06f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pttScale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = TacticalSurfaceCard),
        border = BorderStroke(1.5.dp, mainColor.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Radio,
                        contentDescription = "Rádio PTT",
                        tint = mainColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.radioMode == RadioMode.WIFI_LOCAL) "REDE SUBNET LOCAL" else "CANAL GLOBAL PTT",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }

                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNextChannelClick()
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = TacticalSurface,
                    border = BorderStroke(1.dp, mainColor.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.radioChannel,
                            color = TacticalGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Mudar Canal",
                            tint = TacticalGreen,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            RadioAudioVisualizer(
                audioLevel = state.audioLevel,
                isListeningOrTransmitting = isTransmitting || isReceiving
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(110.dp)
            ) {
                // Glowing Outer Pulse Ring
                Box(
                    modifier = Modifier
                        .size(106.dp)
                        .scale(pttScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    mainColor.copy(alpha = if (isTransmitting) 0.65f else 0.2f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Tactical PTT Button
                Surface(
                    shape = CircleShape,
                    color = if (isTransmitting) TacticalCrimson.copy(alpha = 0.9f) else TacticalSurface,
                    border = BorderStroke(3.dp, mainColor),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .size(86.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPttPressChange(true)
                                    tryAwaitRelease()
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPttPressChange(false)
                                }
                            )
                        }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = if (isTransmitting) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = "Pressione para falar",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isTransmitting) "🎙️ TRANSMITINDO VOOZ..." else if (isReceiving) "🔊 RECEBENDO ÁUDIO..." else state.radioStatusMessage,
                color = if (isTransmitting) TacticalCrimson else if (isReceiving) TacticalGreen else TacticalOrange,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Text(
                text = "Segure o PTT ou os botões de Volume para falar",
                color = NeonTextSecondary,
                fontSize = 9.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun RadioChannelSelectorGrid(
    availableChannels: List<String>,
    selectedChannel: String,
    onChannelSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Text(
            text = "CANAIS DE COMUNICAÇÃO (5 DISPONÍVEIS)",
            color = TacticalOrange,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            availableChannels.take(5).forEach { channel ->
                val isSelected = channel == selectedChannel
                val isVip = channel.contains("CH-05")

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onChannelSelected(channel) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) TacticalSurfaceCard else TacticalSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) TacticalGreen else if (isVip) TacticalAmber else TacticalBorder
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isVip) "CH-05 🔒" else channel.substringBefore(" "),
                            color = if (isSelected) TacticalGreen else if (isVip) TacticalAmber else Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Ch5PasswordDialog(
    onConfirm: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TacticalSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Senha CH-05",
                    tint = TacticalAmber,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CANAL VIP CH-05 🔒",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                Text(
                    text = "Digite a senha tática para acessar o Canal CH-05 VIP:",
                    color = NeonTextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        isError = false
                    },
                    label = { Text("Senha Tática", fontSize = 11.sp, color = NeonTextSecondary) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = isError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TacticalGreen,
                        unfocusedBorderColor = TacticalBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text(
                        text = "Senha incorreta! Acesso negado.",
                        color = TacticalCrimson,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!onConfirm(password)) {
                        isError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TacticalGreen)
            ) {
                Text("ACESSAR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR", fontSize = 11.sp, color = NeonTextSecondary)
            }
        }
    )
}

@Composable
fun AppDownloadSectionFooter() {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = TacticalSurface),
        border = BorderStroke(1.dp, TacticalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Radio,
                    contentDescription = null,
                    tint = TacticalGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "📻 Download APK Rádio PTT v2.2.0 Pro",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/lokaovida-eng/RadioPTTZFlip/releases"))
                    context.startActivity(intent)
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TacticalSurfaceCard),
                border = BorderStroke(1.dp, TacticalGreen)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "BAIXAR",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TacticalGreen
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TacticalGreen,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "Rádio PTT Nextel Cyberpunk Darkside")
@Composable
fun RadioPreview() {
    val sampleState = MainState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TacticalBackground)
            .padding(8.dp)
    ) {
        AppHeader(state = sampleState)
        RadioModeSelector(currentMode = sampleState.radioMode, onModeSelected = {})
        Spacer(modifier = Modifier.height(6.dp))
        RadioPttCard(state = sampleState, onPttPressChange = {}, onNextChannelClick = {})
        Spacer(modifier = Modifier.height(6.dp))
        RadioChannelSelectorGrid(
            availableChannels = listOf("CH-01", "CH-02", "CH-03", "CH-04", "CH-05 🔒"),
            selectedChannel = "CH-01",
            onChannelSelected = {}
        )
    }
}
