package com.meunovoapp.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meunovoapp.app.audio.RadioMode
import com.meunovoapp.app.model.MainState
import com.meunovoapp.app.ui.theme.NeonBorder
import com.meunovoapp.app.ui.theme.NeonCyan
import com.meunovoapp.app.ui.theme.NeonGreen
import com.meunovoapp.app.ui.theme.NeonPink
import com.meunovoapp.app.ui.theme.NeonPurple
import com.meunovoapp.app.ui.theme.NeonSurface
import com.meunovoapp.app.ui.theme.NeonSurfaceCard
import com.meunovoapp.app.ui.theme.NeonTextSecondary

@Composable
fun AppHeader(
    state: MainState
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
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
                            colors = listOf(NeonCyan.copy(alpha = 0.4f), NeonSurface)
                        )
                    )
                    .border(1.5.dp, NeonCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Radio,
                    contentDescription = "Ícone do Rádio",
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "RÁDIO PTT",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Wi-Fi Subnet & Internet Global",
                    color = NeonTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        val statusColor = if (state.isPttPressed) NeonPink else if (state.isReceivingAudio) NeonGreen else NeonCyan
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(statusColor.copy(alpha = 0.15f))
                .border(
                    1.dp,
                    statusColor.copy(alpha = 0.8f),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isPttPressed) "TRANSMITINDO"
                    else if (state.isReceivingAudio) "RECEBENDO"
                    else "SINTONIZADO",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RadioModeSelector(
    currentMode: RadioMode,
    onModeSelected: (RadioMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = NeonSurface),
        border = BorderStroke(1.dp, NeonBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val isWifiSelected = currentMode == RadioMode.WIFI_LOCAL
            val wifiScale by animateFloatAsState(
                targetValue = if (isWifiSelected) 1.02f else 0.98f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "wifiScale"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = wifiScale
                        scaleY = wifiScale
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isWifiSelected) Brush.horizontalGradient(
                            colors = listOf(NeonCyan.copy(alpha = 0.35f), NeonSurfaceCard)
                        ) else Brush.linearGradient(colors = listOf(Color.Transparent, Color.Transparent))
                    )
                    .border(
                        1.dp,
                        if (isWifiSelected) NeonCyan else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onModeSelected(RadioMode.WIFI_LOCAL)
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = "Wi-Fi Local",
                        tint = if (isWifiSelected) NeonCyan else NeonTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WI-FI LOCAL",
                        color = if (isWifiSelected) Color.White else NeonTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isWifiSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            val isGlobalSelected = currentMode == RadioMode.INTERNET_GLOBAL
            val globalScale by animateFloatAsState(
                targetValue = if (isGlobalSelected) 1.02f else 0.98f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "globalScale"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = globalScale
                        scaleY = globalScale
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isGlobalSelected) Brush.horizontalGradient(
                            colors = listOf(NeonPurple.copy(alpha = 0.35f), NeonSurfaceCard)
                        ) else Brush.linearGradient(colors = listOf(Color.Transparent, Color.Transparent))
                    )
                    .border(
                        1.dp,
                        if (isGlobalSelected) NeonPurple else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onModeSelected(RadioMode.INTERNET_GLOBAL)
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = "Internet Global",
                        tint = if (isGlobalSelected) NeonPurple else NeonTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "INTERNET GLOBAL",
                        color = if (isGlobalSelected) Color.White else NeonTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isGlobalSelected) FontWeight.Bold else FontWeight.Medium
                    )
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
            .height(26.dp)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val barCount = 7
        val infiniteTransition = rememberInfiniteTransition(label = "WaveAnim")

        for (i in 0 until barCount) {
            val animPhase by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400 + i * 90, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "barPhase"
            )

            val baseHeight = if (isListeningOrTransmitting) {
                (audioLevel * (0.5f + (i % 3) * 0.25f) + animPhase * 0.4f).coerceIn(0.15f, 1f)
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
                            if (i % 2 == 0) NeonCyan else NeonGreen
                        } else {
                            NeonBorder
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
    val mainColor = if (isTransmitting) NeonPink else if (isReceiving) NeonGreen else NeonCyan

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
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = NeonSurfaceCard),
        border = BorderStroke(1.5.dp, mainColor.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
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
                    shape = RoundedCornerShape(8.dp),
                    color = NeonSurface,
                    border = BorderStroke(1.dp, mainColor.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.radioChannel,
                            color = NeonGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Mudar Canal",
                            tint = NeonGreen,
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
                modifier = Modifier.size(116.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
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

                Surface(
                    shape = CircleShape,
                    color = if (isTransmitting) NeonPink.copy(alpha = 0.9f) else NeonSurface,
                    border = BorderStroke(2.5.dp, mainColor),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .size(90.dp)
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
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isTransmitting) "🎙️ TRANSMITINDO ÁUDIO..." else if (isReceiving) "🔊 RECEBENDO ÁUDIO..." else state.radioStatusMessage,
                color = if (isTransmitting) NeonPink else if (isReceiving) NeonGreen else NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Text(
                text = "Segure o botão central ou botões de Volume para falar",
                color = NeonTextSecondary,
                fontSize = 10.sp,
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
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(
            text = "CANAIS DE RÁDIO",
            color = NeonCyan,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            availableChannels.take(4).forEach { channel ->
                val isSelected = channel == selectedChannel
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onChannelSelected(channel) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) NeonSurfaceCard else NeonSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) NeonGreen else NeonBorder
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = channel.replace(" NEON FM", "").replace(" PTT GLOBAL", ""),
                            color = if (isSelected) NeonGreen else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppDownloadSectionFooter() {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = NeonSurface),
        border = BorderStroke(1.dp, NeonBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Radio,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "📻 Download APK Rádio PTT Z Flip",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/lokaovida-eng/RadioPTTZFlip/releases"))
                    context.startActivity(intent)
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonSurfaceCard),
                border = BorderStroke(1.dp, NeonGreen)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "BAIXAR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreen
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = NeonGreen,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
