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
    state: MainState,
    onOpenServerIpSettings: () -> Unit = {}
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(TacticalRedBright.copy(alpha = 0.40f), TacticalSurface)
                        )
                    )
                    .border(1.5.dp, TacticalRedBright, CircleShape)
                    .clickable { onOpenServerIpSettings() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Radio,
                    contentDescription = "Ícone do Rádio Nextel",
                    tint = TacticalRedBright,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "RÁDIO PTT NEXTEL",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Configurar IP do Servidor",
                        tint = TacticalRedBright,
                        modifier = Modifier
                            .size(15.dp)
                            .clickable { onOpenServerIpSettings() }
                    )
                }
                Text(
                    text = "Comunicador Tático Redside (${state.globalServerIp})",
                    color = NeonTextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        val statusColor = if (state.isPttPressed) TacticalRedBright else if (state.isReceivingAudio) TacticalGreen else TacticalAmber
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
 * iPhone-style Pill Toggle Switch em Tons de Vermelho Tático (WI-FI LOCAL vs INTERNET GLOBAL)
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

            val activeColor = TacticalRedBright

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
                                activeColor.copy(alpha = 0.45f),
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
                            tint = if (isWifiSelected) TacticalRedBright else NeonTextMuted,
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
                            tint = if (!isWifiSelected) TacticalRedBright else NeonTextMuted,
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
        val barCount = 11
        val infiniteTransition = rememberInfiniteTransition(label = "WaveAnim")

        for (i in 0 until barCount) {
            val animPhase by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(350 + i * 70, easing = FastOutSlowInEasing),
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
                    .width(4.dp)
                    .fillMaxHeight(baseHeight)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (isListeningOrTransmitting) {
                            if (i % 2 == 0) TacticalRedBright else TacticalRedDark
                        } else {
                            TacticalBorder
                        }
                    )
            )
        }
    }
}

/**
 * Botão PTT Tático Nextel Vermelho com Beep Autêntico e Anel em Relevo Metálico
 */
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
    val mainColor = if (isTransmitting) TacticalRedBright else if (isReceiving) TacticalGreen else TacticalRed

    val infiniteTransition = rememberInfiniteTransition(label = "PttPulse")
    val pttScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isTransmitting) 1.10f else if (isReceiving) 1.05f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pttScale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = TacticalSurfaceCard),
        border = BorderStroke(1.5.dp, mainColor.copy(alpha = 0.85f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                    shape = RoundedCornerShape(10.dp),
                    color = TacticalSurface,
                    border = BorderStroke(1.dp, mainColor.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.radioChannel,
                            color = TacticalRedBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Mudar Canal",
                            tint = TacticalRedBright,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            RadioAudioVisualizer(
                audioLevel = state.audioLevel,
                isListeningOrTransmitting = isTransmitting || isReceiving
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Botão PTT Tático Metálico Vermelho Nextel
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(120.dp)
            ) {
                // Brilho Pulsante Externo
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .scale(pttScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    mainColor.copy(alpha = if (isTransmitting) 0.65f else 0.25f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Anel Metálico Relevo Vermelho Darkside
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF4A1024),
                                    Color(0xFF1B050D)
                                )
                            )
                        )
                        .border(2.dp, mainColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // Botão Interno de Pressão PTT
                    Surface(
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(
                                if (isTransmitting) {
                                    Brush.radialGradient(
                                        colors = listOf(TacticalRedBright, Color(0xFF880011))
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFF2C0D1B),
                                            Color(0xFF12040B)
                                        )
                                    )
                                }
                            )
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
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isTransmitting) Icons.Default.Mic else Icons.Default.MicOff,
                                    contentDescription = "Pressione para falar",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = if (isTransmitting) "PTT ON" else "NEXTEL",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isTransmitting) "🎙️ TRANSMITINDO VOZ PTT..." else if (isReceiving) "🔊 RECEBENDO ÁUDIO..." else state.radioStatusMessage,
                color = if (isTransmitting) TacticalRedBright else if (isReceiving) TacticalGreen else TacticalRedBright,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Text(
                text = "Segure o PTT ou botões físicos de Volume para falar",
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
            text = "CANAIS TÁTICOS (5 DISPONÍVEIS)",
            color = TacticalRedBright,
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
                        if (isSelected) TacticalRedBright else if (isVip) TacticalAmber else TacticalBorder
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isVip) "CH-05 🔒" else channel.substringBefore(" "),
                            color = if (isSelected) TacticalRedBright else if (isVip) TacticalAmber else Color.White,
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
fun PaypalDonateButton(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                try {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.paypal.com/donate/?hosted_button_id=REPB3R2VW4AVA")
                    )
                    context.startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
        colors = CardDefaults.cardColors(containerColor = TacticalSurfaceCard),
        border = BorderStroke(1.dp, TacticalRedBright)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (compact) 4.dp else 6.dp, horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Doar PayPal",
                tint = TacticalRedBright,
                modifier = Modifier.size(if (compact) 12.dp else 15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "APOIAR PROJETO NO PAYPAL 💳",
                fontSize = if (compact) 9.sp else 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
}

@Composable
fun GlobalServerIpDialog(
    currentIp: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var ipText by remember { mutableStateOf(currentIp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TacticalSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Servidor Global IP",
                    tint = TacticalRedBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SERVIDOR GLOBAL IP 🌐",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                Text(
                    text = "Digite o IP Público ou Domínio do seu Servidor de Relay PTT Global:",
                    color = NeonTextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                OutlinedTextField(
                    value = ipText,
                    onValueChange = { ipText = it },
                    label = { Text("IP / Host do Servidor", fontSize = 11.sp, color = NeonTextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TacticalRedBright,
                        unfocusedBorderColor = TacticalBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(ipText) },
                colors = ButtonDefaults.buttonColors(containerColor = TacticalRedBright)
            ) {
                Text("SALVAR IP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
                        focusedBorderColor = TacticalRedBright,
                        unfocusedBorderColor = TacticalBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text(
                        text = "Senha incorreta! Acesso negado.",
                        color = TacticalRedBright,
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
                colors = ButtonDefaults.buttonColors(containerColor = TacticalRedBright)
            ) {
                Text("ACESSAR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
            .padding(horizontal = 12.dp, vertical = 2.dp)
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
                    tint = TacticalRedBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "📻 Download APK Rádio PTT v2.3.1 Pro",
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
                border = BorderStroke(1.dp, TacticalRedBright)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "BAIXAR",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TacticalRedBright
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TacticalRedBright,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "Rádio PTT Nextel Cyberpunk Darkside Red")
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
        PaypalDonateButton()
    }
}
