package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CreationEntity
import com.example.data.model.CreationType
import com.example.data.model.StudioCatalog
import com.example.ui.components.BundledImage
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentAmber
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GalleryScreen(
    creations: List<CreationEntity>,
    activeFilter: CreationType?,
    onSelectFilter: (CreationType?) -> Unit,
    onDelete: (Long) -> Unit,
    onCreateNew: () -> Unit
) {
    val filtered = remember(creations, activeFilter) {
        if (activeFilter == null) creations
        else creations.filter { it.type == activeFilter.name }
    }
    var selectedItem by remember { mutableStateOf<CreationEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LunaDarkBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Galería Local",
                subtitle = "${filtered.size} elementos guardados en el dispositivo",
                icon = Icons.Rounded.PhotoLibrary
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChipItem(
                        label = "Todo (${creations.size})",
                        selected = activeFilter == null,
                        onClick = { onSelectFilter(null) },
                        testTag = "gallery_filter_all"
                    )
                }
                items(CreationType.entries) { type ->
                    val count = creations.count { it.type == type.name }
                    FilterChipItem(
                        label = "${type.label} ($count)",
                        selected = activeFilter == type,
                        onClick = { onSelectFilter(type) },
                        testTag = "gallery_filter_${type.name.lowercase()}"
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    color = LunaCardBg,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LunaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No hay creaciones en esta vista",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Crea una vista previa de imagen, un plan de vídeo o un guion técnico para guardarlo en tu galería local.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        GradientActionButton(
                            text = "Ir a Crear Imagen",
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onCreateNew
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                GalleryItemCard(
                    item = item,
                    onClick = { selectedItem = item },
                    onDelete = { onDelete(item.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    selectedItem?.let { item ->
        val dateText = remember(item.createdAt) {
            SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "ES")).format(Date(item.createdAt))
        }
        AlertDialog(
            onDismissRequest = { selectedItem = null },
            containerColor = LunaCardBg,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 2
                    )
                    IconButton(onClick = { selectedItem = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar",
                            tint = TextSecondary
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val file = item.localUri?.let { File(it) }
                    if (file != null && file.exists()) {
                        AsyncImage(
                            model = file,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Text(
                        text = "${item.type} · ${item.style} · ${item.aspectRatio}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentCyan
                    )
                    Text(
                        text = item.prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    if (item.metadataJson.isNotBlank()) {
                        Surface(
                            color = LunaInputBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LunaBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.metadataJson,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Text(
                        text = "Guardado: $dateText",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(item.id)
                        selectedItem = null
                    }
                ) {
                    Text("Eliminar", color = AccentRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItem = null }) {
                    Text("Cerrar", color = AccentIndigoLight)
                }
            }
        )
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) AccentIndigo.copy(alpha = 0.24f) else LunaCardBg,
        border = BorderStroke(1.dp, if (selected) AccentIndigo else LunaBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else TextSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun GalleryItemCard(
    item: CreationEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val typeColor = when (item.type) {
        CreationType.IMAGE.name -> AccentIndigoLight
        CreationType.VIDEO.name -> AccentCyan
        else -> AccentAmber
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = LunaCardBg,
        border = BorderStroke(1.dp, LunaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LunaInputBg)
            ) {
                val file = item.localUri?.let { File(it) }
                if (file != null && file.exists()) {
                    AsyncImage(
                        model = file,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val avatar = StudioCatalog.avatarById(item.avatarId)
                    BundledImage(
                        resId = avatar.imageRes,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.type,
                    style = MaterialTheme.typography.labelSmall,
                    color = typeColor
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("gallery_delete_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Eliminar ${item.title}",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
