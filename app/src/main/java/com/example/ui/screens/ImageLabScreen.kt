package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AspectRatioOption
import com.example.data.model.AvatarProfile
import com.example.data.model.ImageLabTab
import com.example.data.model.StudioCatalog
import com.example.data.model.VisualStyle
import com.example.ui.ImageLabState
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.AvatarPickerRow
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentIndigoLight
import com.example.ui.theme.LunaBorder
import com.example.ui.theme.LunaCardBg
import com.example.ui.theme.LunaDarkBg
import com.example.ui.theme.LunaInputBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ImageLabScreen(
    state: ImageLabState,
    onSelectTab: (ImageLabTab) -> Unit,
    onPromptChange: (String) -> Unit,
    onEnhancePrompt: () -> Unit,
    onSelectAvatar: (AvatarProfile) -> Unit,
    onSelectStyle: (VisualStyle) -> Unit,
    onSelectAspect: (AspectRatioOption) -> Unit,
    onGenerate: () -> Unit,
    onSaveToGallery: (Int?) -> Unit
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
                title = "Laboratorio de Imagen",
                subtitle = "Composición visual con estilos cinematográficos y avatares sintéticos",
                icon = Icons.Rounded.AutoAwesome
            )
        }

        item {
            AiSampleNoticeBanner()
        }

        // Mode Tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ImageLabTab.entries) { tab ->
                    val selected = tab == state.activeTab
                    val icon = when (tab) {
                        ImageLabTab.TEXT_TO_IMAGE -> Icons.Rounded.TextFields
                        ImageLabTab.AVATAR_PROMPT -> Icons.Rounded.Person
                        ImageLabTab.VARIATIONS_4X -> Icons.Rounded.GridView
                    }
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) AccentIndigo.copy(alpha = 0.2f) else LunaCardBg,
                        border = BorderStroke(
                            1.dp,
                            if (selected) AccentIndigo.copy(alpha = 0.6f) else LunaBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("img_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) AccentIndigoLight else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) AccentIndigoLight else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Preview Frame
        item {
            StudioCard(containerColor = LunaCardBg) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.isGenerating) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(LunaInputBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = AccentIndigoLight)
                                Text(
                                    text = "Renderizando vista previa local...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else if (state.activeTab == ImageLabTab.VARIATIONS_4X && state.variationBitmaps.size == 4) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (row in 0..1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (col in 0..1) {
                                        val idx = row * 2 + col
                                        val bmp = state.variationBitmaps[idx]
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(LunaInputBg)
                                                .clickable { onSaveToGallery(idx) }
                                                .testTag("img_variation_$idx")
                                        ) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "Variación ${idx + 1}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Surface(
                                                color = LunaDarkBg.copy(alpha = 0.78f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = "V${idx + 1} · Guardar",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (state.previewBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(state.selectedAspect.ratio.coerceIn(0.65f, 1.85f))
                                .clip(RoundedCornerShape(14.dp))
                                .background(LunaInputBg)
                        ) {
                            Image(
                                bitmap = state.previewBitmap.asImageBitmap(),
                                contentDescription = "Vista previa generada",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(LunaInputBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Configura tu escena y pulsa Generar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    if (state.statusMessage != null) {
                        Text(
                            text = state.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentCyan,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (state.previewBitmap != null && state.activeTab != ImageLabTab.VARIATIONS_4X) {
                        Surface(
                            onClick = { onSaveToGallery(null) },
                            shape = RoundedCornerShape(12.dp),
                            color = LunaInputBg,
                            border = BorderStroke(1.dp, LunaBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("img_save_gallery_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Guardar en Pictures/LunaAI",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Prompt Input Card
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PROMPT / DESCRIPCIÓN VISUAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !state.isEnhancing, onClick = onEnhancePrompt)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("img_enhance_prompt_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (state.isEnhancing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        strokeWidth = 1.5.dp,
                                        color = AccentIndigoLight
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = AccentIndigoLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "Mejorar (ejemplo)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AccentIndigoLight
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.prompt,
                        onValueChange = onPromptChange,
                        placeholder = {
                            Text(
                                "Ej: Retrato cinematográfico con luces de neón y lente 85mm...",
                                color = TextSecondary
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentIndigo,
                            unfocusedBorderColor = LunaBorder,
                            focusedContainerColor = LunaInputBg,
                            unfocusedContainerColor = LunaInputBg,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("img_prompt_input")
                    )
                }
            }
        }

        // Synthetic Avatar Picker
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "PERSONAJE SINTÉTICO BASE",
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

        // Styles & Aspect Ratio
        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ESTILO CINEMATOGRÁFICO",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(VisualStyle.entries) { style ->
                                val selected = style == state.selectedStyle
                                Surface(
                                    onClick = { onSelectStyle(style) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) AccentIndigo.copy(alpha = 0.22f) else LunaInputBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) AccentIndigo else LunaBorder
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("img_style_${style.id.lowercase()}")
                                ) {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "RELACIÓN DE ASPECTO",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AspectRatioOption.entries.forEach { aspect ->
                                val selected = aspect == state.selectedAspect
                                Surface(
                                    onClick = { onSelectAspect(aspect) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) AccentCyan.copy(alpha = 0.2f) else LunaInputBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) AccentCyan else LunaBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("img_aspect_${aspect.id}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = aspect.id,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color.White else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Primary Generate Button
        item {
            GradientActionButton(
                text = if (state.activeTab == ImageLabTab.VARIATIONS_4X) {
                    "Generar 4 Variaciones Locales"
                } else {
                    "Generar Vista Previa Sintética"
                },
                icon = Icons.Rounded.AutoAwesome,
                isLoading = state.isGenerating,
                onClick = onGenerate,
                modifier = Modifier.testTag("img_generate_button")
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
