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
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.DeviceTelemetry
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentIndigoLight
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.LunaBorder
import com.example.ui.theme.LunaDarkBg
import com.example.ui.theme.LunaInputBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun HyperOsScreen(
    telemetry: DeviceTelemetry,
    turboEnabled: Boolean,
    onToggleTurbo: (Boolean) -> Unit,
    onRefresh: () -> Unit
) {
    val ramProgress = if (telemetry.totalRamMb > 0) {
        (telemetry.usedRamMb.toFloat() / telemetry.totalRamMb.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val usedStorageGb = (telemetry.totalStorageGb - telemetry.availableStorageGb).coerceAtLeast(0.0)
    val storageProgress = if (telemetry.totalStorageGb > 0) {
        (usedStorageGb / telemetry.totalStorageGb).toFloat().coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LunaDarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SectionHeader(
                        title = "Monitor HyperOS Turbo",
                        subtitle = "Telemetría real del dispositivo Android",
                        icon = Icons.Rounded.Memory
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("hyperos_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Actualizar telemetría",
                        tint = AccentCyan
                    )
                }
            }
        }

        item {
            StudioCard(borderColor = AccentIndigo.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Prioridad de Render Local",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (turboEnabled) {
                                "Activo · Composición optimizada en hilo de fondo"
                            } else {
                                "Modo equilibrado para ahorro de energía"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = turboEnabled,
                        onCheckedChange = onToggleTurbo,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AccentEmerald
                        ),
                        modifier = Modifier.testTag("hyperos_turbo_switch")
                    )
                }
            }
        }

        item {
            StudioCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = telemetry.deviceModel,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Android ${telemetry.androidVersion} (API ${telemetry.sdkInt}) · ${telemetry.cpuCores} núcleos CPU",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentIndigoLight
                    )

                    // RAM Bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "MEMORIA RAM EN USO",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${telemetry.usedRamMb} / ${telemetry.totalRamMb} MB",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentCyan
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ramProgress },
                            color = AccentCyan,
                            trackColor = LunaInputBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }

                    // Storage Bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "ALMACENAMIENTO INTERNO",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.1f GB libres de %.1f GB",
                                    telemetry.availableStorageGb,
                                    telemetry.totalStorageGb
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentViolet
                            )
                        }
                        LinearProgressIndicator(
                            progress = { storageProgress },
                            color = AccentViolet,
                            trackColor = LunaInputBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = "ESTADO TÉRMICO",
                    value = telemetry.thermalStatusLabel,
                    icon = Icons.Rounded.Thermostat,
                    accent = AccentEmerald,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "MEMORIA BAJA",
                    value = if (telemetry.isLowMemory) "Alerta" else "Holgada",
                    icon = Icons.Rounded.Storage,
                    accent = AccentIndigoLight,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = LunaInputBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LunaBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
        }
    }
}
