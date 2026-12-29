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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AspectRatioOption
import com.example.data.model.StudioSettings
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentIndigoLight
import com.example.ui.theme.AccentRose
import com.example.ui.theme.LunaBorder
import com.example.ui.theme.LunaCardBg
import com.example.ui.theme.LunaDarkBg
import com.example.ui.theme.LunaInputBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: StudioSettings,
    savedCount: Int,
    onSetAspect: (AspectRatioOption) -> Unit,
    onSetQuality: (String) -> Unit,
    onSetWatermark: (Boolean) -> Unit,
    onSetAutoSave: (Boolean) -> Unit,
    onClearGallery: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LunaDarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Ajustes del Estudio",
                subtitle = "Preferencias locales guardadas con DataStore",
                icon = Icons.Rounded.Settings
            )
        }

        item {
            AiSampleNoticeBanner()
        }

        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "RELACIÓN DE ASPECTO PREDETERMINADA",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AspectRatioOption.entries.forEach { aspect ->
                            val selected = settings.defaultAspectRatio == aspect
                            Surface(
                                onClick = { onSetAspect(aspect) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AccentIndigo.copy(alpha = 0.24f) else LunaInputBg,
                                border = BorderStroke(1.dp, if (selected) AccentIndigo else LunaBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = aspect.id,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "CALIDAD DE EXPORTACIÓN",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("1080p HD", "4K UHD").forEach { quality ->
                            val selected = settings.exportQuality == quality
                            Surface(
                                onClick = { onSetQuality(quality) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AccentCyan.copy(alpha = 0.22f) else LunaInputBg,
                                border = BorderStroke(1.dp, if (selected) AccentCyan else LunaBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = quality,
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

        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsSwitchRow(
                        title = "Etiqueta visual Luna AI",
                        subtitle = "Añade sello de estilo en las vistas previas exportadas",
                        checked = settings.addWatermark,
                        onCheckedChange = onSetWatermark,
                        testTag = "settings_watermark_switch"
                    )
                    SettingsSwitchRow(
                        title = "Auto-guardar en Galería",
                        subtitle = "Almacena nuevas composiciones en Room automáticamente",
                        checked = settings.autoSaveToGallery,
                        onCheckedChange = onSetAutoSave,
                        testTag = "settings_autosave_switch"
                    )
                }
            }
        }

        item {
            StudioCard(borderColor = AccentRose.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Limpiar Galería Local",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "$savedCount registros almacenados localmente",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        onClick = { confirmClear = true },
                        enabled = savedCount > 0,
                        shape = RoundedCornerShape(10.dp),
                        color = AccentRose.copy(alpha = if (savedCount > 0) 0.16f else 0.06f),
                        border = BorderStroke(1.dp, AccentRose.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_clear_gallery_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = AccentRose,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Limpiar",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentRose
                            )
                        }
                    }
                }
            }
        }

        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Luna AI Studio v2.4",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Estado IA: Respuestas de ejemplo locales. Puedes conectar Gemini en vivo habilitando Firebase AI Logic en AI Studio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = LunaCardBg,
            title = { Text("¿Limpiar galería local?", color = TextPrimary) },
            text = {
                Text(
                    "Se eliminarán los $savedCount elementos guardados en la base de datos local de la app.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearGallery()
                        confirmClear = false
                    }
                ) {
                    Text("Eliminar todo", color = AccentRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Cancelar", color = AccentIndigoLight)
                }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentIndigo
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
