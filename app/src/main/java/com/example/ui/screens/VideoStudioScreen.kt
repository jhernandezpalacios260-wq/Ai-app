package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AvatarProfile
import com.example.data.model.CameraMotion
import com.example.data.model.StudioCatalog
import com.example.data.model.VoicePreset
import com.example.ui.VideoStudioState
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.AvatarPickerRow
import com.example.ui.components.BundledImage
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentIndigoLight
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.LunaBorder
import com.example.ui.theme.LunaCardBg
import com.example.ui.theme.LunaDarkBg
import com.example.ui.theme.LunaInputBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun VideoStudioScreen(
    state: VideoStudioState,
    onPromptChange: (String) -> Unit,
    onDialogueChange: (String) -> Unit,
    onSelectAvatar: (AvatarProfile) -> Unit,
    onSelectMotion: (CameraMotion) -> Unit,
    onSelectVoice: (VoicePreset) -> Unit,
    onFocalLengthChange: (Int) -> Unit,
    onDurationChange: (Int) -> Unit,
    onFpsChange: (Int) -> Unit,
    onTogglePreview: () -> Unit,
    onGeneratePlan: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cameraSim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cameraPhase"
    )
    val effectivePhase = if (state.isPlayingPreview) phase else 0.5f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LunaDarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Estudio de Vídeo",
                subtitle = "Simulador de cámara 3D, óptica y dirección de lip-sync",
                icon = Icons.Rounded.SmartDisplay
            )
        }

        item {
            AiSampleNoticeBanner()
        }

        // Animated Camera Preview Stage
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black)
                    ) {
                        val scale = when (state.selectedMotion) {
                            CameraMotion.DOLLY_IN -> 1.06f + effectivePhase * 0.22f
                            CameraMotion.ORBIT_3D -> 1.18f
                            CameraMotion.HANDHELD -> 1.12f
                            else -> 1.14f
                        }
                        val transX = when (state.selectedMotion) {
                            CameraMotion.PAN_LEFT -> (0.5f - effectivePhase) * 80f
                            CameraMotion.ORBIT_3D -> sin(effectivePhase * PI.toFloat()) * 42f
                            CameraMotion.HANDHELD -> sin(effectivePhase * 12f) * 9f
                            else -> 0f
                        }
                        val transY = when (state.selectedMotion) {
                            CameraMotion.CRANE_UP -> (0.5f - effectivePhase) * 48f
                            CameraMotion.HANDHELD -> sin(effectivePhase * 17f) * 6f
                            else -> 0f
                        }
                        val rotY = when (state.selectedMotion) {
                            CameraMotion.ORBIT_3D -> (effectivePhase - 0.5f) * 14f
                            else -> 0f
                        }

                        BundledImage(
                            resId = state.selectedAvatar.imageRes,
                            contentDescription = "Previsualización de vídeo ${state.selectedAvatar.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = transX
                                    translationY = transY
                                    rotationY = rotY
                                }
                        )

                        // Cinema Letterbox & HUD overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to LunaDarkBg.copy(alpha = 0.5f),
                                        0.35f to Color.Transparent,
                                        0.72f to Color.Transparent,
                                        1f to LunaDarkBg.copy(alpha = 0.85f)
                                    )
                                )
                        )

                        // Top HUD Pills
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = LunaDarkBg.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${state.focalLengthMm}mm · ${state.fps} FPS · ${state.durationSec}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = LunaDarkBg.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(
                                                if (state.isPlayingPreview) AccentEmerald else TextSecondary,
                                                CircleShape
                                            )
                                    )
                                    Text(
                                        text = state.selectedMotion.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        // Bottom Play Control & Lip-Sync Waveform
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onTogglePreview,
                                modifier = Modifier.testTag("video_play_toggle")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(AccentIndigo, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (state.isPlayingPreview) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (state.isPlayingPreview) "Pausar vista previa" else "Reproducir vista previa",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Subtle live voice waveform visualization
                            Canvas(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(22.dp)
                            ) {
                                val bars = 26
                                val gap = 4.dp.toPx()
                                val barW = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(2f)
                                for (i in 0 until bars) {
                                    val wave = if (state.isPlayingPreview) {
                                        (sin(effectivePhase * 16f + i * 0.65f) * 0.5f + 0.5f)
                                    } else {
                                        0.2f
                                    }
                                    val barH = size.height * (0.18f + wave * 0.8f)
                                    val y = (size.height - barH) / 2f
                                    drawRoundRect(
                                        color = if (i % 3 == 0) AccentCyan else AccentIndigoLight,
                                        topLeft = Offset(i * (barW + gap), y),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(4f, 4f)
                                    )
                                }
                            }

                            Text(
                                text = state.selectedVoice.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                    }

                    Text(
                        text = "Vista previa interactiva de movimiento de cámara (${state.selectedMotion.description}). La generación de vídeo cloud requiere Firebase AI Logic.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Avatar Picker
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "PROTAGONISTA SINTÉTICO",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    AvatarPickerRow(
                        avatars = StudioCatalog.avatars,
                        selectedAvatar = state.selectedAvatar,
                        onSelect = onSelectAvatar
                    )
                }
            }
        }

        // Camera Motion & Lens Controls
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "MOVIMIENTO DE CÁMARA 3D",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CameraMotion.entries) { motion ->
                            val selected = motion == state.selectedMotion
                            Surface(
                                onClick = { onSelectMotion(motion) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AccentViolet.copy(alpha = 0.24f) else LunaInputBg,
                                border = BorderStroke(1.dp, if (selected) AccentViolet else LunaBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("video_motion_${motion.id}")
                            ) {
                                Text(
                                    text = motion.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "DISTANCIA FOCAL DE LENTE",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${state.focalLengthMm} mm",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentCyan
                            )
                        }
                        Slider(
                            value = state.focalLengthMm.toFloat(),
                            onValueChange = { onFocalLengthChange(it.toInt()) },
                            valueRange = 16f..135f,
                            colors = SliderDefaults.colors(
                                thumbColor = AccentIndigoLight,
                                activeTrackColor = AccentIndigo,
                                inactiveTrackColor = LunaInputBg
                            ),
                            modifier = Modifier.testTag("video_focal_slider")
                        )
                    }

                    // Duration & FPS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "DURACIÓN",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(5, 10, 15).forEach { sec ->
                                    val selected = state.durationSec == sec
                                    Surface(
                                        onClick = { onDurationChange(sec) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) AccentIndigo.copy(alpha = 0.25f) else LunaInputBg,
                                        border = BorderStroke(1.dp, if (selected) AccentIndigo else LunaBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${sec}s",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) Color.White else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "CUADROS / SEG",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(24, 30, 60).forEach { fps ->
                                    val selected = state.fps == fps
                                    Surface(
                                        onClick = { onFpsChange(fps) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) AccentCyan.copy(alpha = 0.22f) else LunaInputBg,
                                        border = BorderStroke(1.dp, if (selected) AccentCyan else LunaBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$fps",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) Color.White else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scene Prompt & Lip-Sync Voice
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "ACCIÓN DE ESCENA",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = state.prompt,
                        onValueChange = onPromptChange,
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentViolet,
                            unfocusedBorderColor = LunaBorder,
                            focusedContainerColor = LunaInputBg,
                            unfocusedContainerColor = LunaInputBg,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("video_prompt_input")
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "VOZ & DIÁLOGO LIP-SYNC",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VoicePreset.entries) { voice ->
                            val selected = voice == state.selectedVoice
                            Surface(
                                onClick = { onSelectVoice(voice) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AccentCyan.copy(alpha = 0.2f) else LunaInputBg,
                                border = BorderStroke(1.dp, if (selected) AccentCyan else LunaBorder),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(
                                        text = voice.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else TextPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = voice.tone,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.dialogue,
                        onValueChange = onDialogueChange,
                        placeholder = { Text("Escribe la línea de voz...", color = TextSecondary) },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentCyan,
                            unfocusedBorderColor = LunaBorder,
                            focusedContainerColor = LunaInputBg,
                            unfocusedContainerColor = LunaInputBg,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("video_dialogue_input")
                    )
                }
            }
        }

        // Generate Action & Plan Output
        item {
            GradientActionButton(
                text = "Generar Plan de Vídeo y Guardar",
                icon = Icons.Rounded.Videocam,
                isLoading = state.isGenerating,
                brush = Brush.horizontalGradient(listOf(AccentViolet, AccentCyan)),
                onClick = onGeneratePlan,
                modifier = Modifier.testTag("video_generate_button")
            )
        }

        if (state.videoPlan != null) {
            item {
                val plan = state.videoPlan
                StudioCard(borderColor = AccentCyan.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = plan.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Surface(
                            color = LunaInputBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LunaBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Voz (${plan.voice.label}): \"${plan.dialogue}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = AccentCyan,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
