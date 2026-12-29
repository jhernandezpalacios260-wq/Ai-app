package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AvatarProfile
import com.example.data.model.CameraMotion
import com.example.data.model.DirectorShot
import com.example.data.model.StudioCatalog
import com.example.ui.DirectorState
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.AvatarPickerRow
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentIndigoLight
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.LunaBorder
import com.example.ui.theme.LunaCardBg
import com.example.ui.theme.LunaDarkBg
import com.example.ui.theme.LunaInputBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DirectorScreen(
    state: DirectorState,
    onIdeaChange: (String) -> Unit,
    onSelectGenre: (String) -> Unit,
    onSelectAvatar: (AvatarProfile) -> Unit,
    onShotCountChange: (Int) -> Unit,
    onGenerateScript: () -> Unit,
    onSaveScript: () -> Unit,
    onSendShotToImage: (String) -> Unit,
    onSendShotToVideo: (String, String, CameraMotion) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LunaDarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Director IA",
                subtitle = "Planificación de guion, ópticas, iluminación y tomas",
                icon = Icons.Rounded.Movie
            )
        }

        item {
            AiSampleNoticeBanner()
        }

        // Story Idea & Genre
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "IDEA / SINOPSIS DEL PROYECTO",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = state.idea,
                        onValueChange = onIdeaChange,
                        placeholder = { Text("Ej: Una escena nocturna futurista sobre...", color = TextSecondary) },
                        minLines = 3,
                        maxLines = 5,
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
                            .testTag("director_idea_input")
                    )

                    Text(
                        text = "GÉNERO CINEMATOGRÁFICO",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(StudioCatalog.genres) { genre ->
                            val selected = genre == state.selectedGenre
                            Surface(
                                onClick = { onSelectGenre(genre) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AccentCyan.copy(alpha = 0.22f) else LunaInputBg,
                                border = BorderStroke(1.dp, if (selected) AccentCyan else LunaBorder),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // Shot Count Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "NÚMERO DE TOMAS",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Entre 2 y 5 planos secuenciales",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            color = LunaInputBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LunaBorder)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onShotCountChange(state.shotCount - 1) },
                                    enabled = state.shotCount > 2
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Reducir tomas",
                                        tint = if (state.shotCount > 2) TextPrimary else TextSecondary
                                    )
                                }
                                Text(
                                    text = "${state.shotCount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AccentCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(
                                    onClick = { onShotCountChange(state.shotCount + 1) },
                                    enabled = state.shotCount < 5
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Aumentar tomas",
                                        tint = if (state.shotCount < 5) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cast Picker
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "REPARTO SINTÉTICO PRINCIPAL",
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

        // Generate Script Button
        item {
            GradientActionButton(
                text = "Generar Guion Técnico (Ejemplo)",
                icon = Icons.Rounded.AutoAwesome,
                isLoading = state.isGenerating,
                brush = Brush.horizontalGradient(listOf(AccentIndigo, AccentCyan)),
                onClick = onGenerateScript,
                modifier = Modifier.testTag("director_generate_button")
            )
        }

        // Script Output
        val script = state.script
        if (script != null) {
            item {
                StudioCard(borderColor = AccentIndigo.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = script.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${script.shots.size} tomas · ${script.shots.sumOf { it.durationSec }}s totales",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentCyan
                                )
                            }
                            Surface(
                                onClick = onSaveScript,
                                shape = RoundedCornerShape(10.dp),
                                color = AccentIndigo.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, AccentIndigo),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("director_save_script_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BookmarkAdd,
                                        contentDescription = null,
                                        tint = AccentIndigoLight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Guardar",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Text(
                            text = script.synopsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            items(script.shots, key = { it.number }) { shot ->
                DirectorShotCard(
                    shot = shot,
                    onSendToImage = { onSendShotToImage(shot.visualPrompt) },
                    onSendToVideo = {
                        onSendShotToVideo(shot.visualPrompt, shot.voiceover, shot.motion)
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun DirectorShotCard(
    shot: DirectorShot,
    onSendToImage: () -> Unit,
    onSendToVideo: () -> Unit
) {
    Surface(
        color = LunaCardBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LunaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(AccentViolet.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${shot.number}",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentIndigoLight
                        )
                    }
                    Text(
                        text = shot.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Text(
                    text = "${shot.durationSec}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentCyan
                )
            }

            Surface(
                color = LunaInputBg,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Cámara: ${shot.cameraAngle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Lente: ${shot.lens} · Luz: ${shot.lighting}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Text(
                text = shot.visualPrompt,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
            Text(
                text = "Voz en off: \"${shot.voiceover}\"",
                style = MaterialTheme.typography.bodySmall,
                color = AccentCyan
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onSendToImage,
                    shape = RoundedCornerShape(10.dp),
                    color = LunaInputBg,
                    border = BorderStroke(1.dp, LunaBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = AccentIndigoLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "A Imagen",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
                Surface(
                    onClick = onSendToVideo,
                    shape = RoundedCornerShape(10.dp),
                    color = LunaInputBg,
                    border = BorderStroke(1.dp, LunaBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "A Vídeo",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
