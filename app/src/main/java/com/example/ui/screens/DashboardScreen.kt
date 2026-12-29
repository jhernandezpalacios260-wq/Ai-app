package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CreationEntity
import com.example.data.model.AvatarProfile
import com.example.data.model.StudioCatalog
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.BundledImage
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentAmber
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
import java.io.File

@Composable
fun DashboardScreen(
    recentCreations: List<CreationEntity>,
    onNavigateImageLab: () -> Unit,
    onNavigateVideoStudio: () -> Unit,
    onNavigateDirector: () -> Unit,
    onNavigateAvatars: () -> Unit,
    onNavigateGallery: () -> Unit,
    onAvatarQuickStart: (AvatarProfile) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LunaDarkBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(LunaCardBg)
                    .borderWithRadius()
            ) {
                BundledImage(
                    resId = R.drawable.img_hero_studio,
                    contentDescription = "Estudio cinematográfico Luna AI",
                    modifier = Modifier
                        .matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                // Atmospheric directional scrim so left typography is razor crisp
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to LunaDarkBg.copy(alpha = 0.94f),
                                0.58f to LunaDarkBg.copy(alpha = 0.78f),
                                1f to AccentIndigo.copy(alpha = 0.25f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = AccentIndigo.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AccentIndigo.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Estudio Cinematográfico Local",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentIndigoLight
                            )
                        }
                    }

                    Text(
                        text = "Crea escenas e imágenes cinematográficas con estilo pro",
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        modifier = Modifier.fillMaxWidth(0.92f)
                    )

                    Text(
                        text = "Controla lentes, cámara, voces y storyboards desde el Director IA. Guarda tus proyectos directo en tu dispositivo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientActionButton(
                            text = "Director IA",
                            icon = Icons.Rounded.MovieCreation,
                            onClick = onNavigateDirector,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_open_director")
                        )
                        Surface(
                            onClick = onNavigateVideoStudio,
                            shape = RoundedCornerShape(14.dp),
                            color = LunaInputBg.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, LunaBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("dashboard_open_video")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Crear Vídeo",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Honest AI status notice
        item {
            AiSampleNoticeBanner()
        }

        // Quick Creation Modules Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "MÓDULOS DE CREACIÓN",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleCard(
                        title = "Crear Imagen",
                        subtitle = "Retrato, estilos 8K y 4x variaciones",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = AccentIndigo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_create_image"),
                        onClick = onNavigateImageLab
                    )
                    ModuleCard(
                        title = "Crear Vídeo",
                        subtitle = "Cámara 3D, lente y voz lip-sync",
                        icon = Icons.Rounded.SmartDisplay,
                        accent = AccentViolet,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_create_video"),
                        onClick = onNavigateVideoStudio
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleCard(
                        title = "Director IA",
                        subtitle = "Guion y tomas automáticas",
                        icon = Icons.Rounded.Movie,
                        accent = AccentCyan,
                        badge = "PRO",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_director"),
                        onClick = onNavigateDirector
                    )
                    ModuleCard(
                        title = "Personajes IA",
                        subtitle = "Modelos sintéticos listos",
                        icon = Icons.Rounded.TheaterComedy,
                        accent = AccentEmerald,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_avatars"),
                        onClick = onNavigateAvatars
                    )
                }
                Surface(
                    onClick = onNavigateGallery,
                    shape = RoundedCornerShape(16.dp),
                    color = LunaCardBg,
                    border = BorderStroke(1.dp, LunaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("module_gallery")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(AccentAmber.copy(alpha = 0.14f), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Galería Local",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Guardado directo en Pictures/LunaAI · ${recentCreations.size} elementos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Text(
                            text = "Abrir →",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentAmber
                        )
                    }
                }
            }
        }

        // Featured Synthetic Characters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Personajes Sintéticos",
                    actionLabel = "Ver todos",
                    onActionClick = onNavigateAvatars
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(StudioCatalog.avatars, key = { it.id }) { avatar ->
                        Surface(
                            onClick = { onAvatarQuickStart(avatar) },
                            shape = RoundedCornerShape(16.dp),
                            color = LunaCardBg,
                            border = BorderStroke(1.dp, LunaBorder),
                            modifier = Modifier
                                .width(150.dp)
                                .testTag("dashboard_avatar_${avatar.id}")
                        ) {
                            Column {
                                BundledImage(
                                    resId = avatar.imageRes,
                                    contentDescription = "Personaje sintético ${avatar.name}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                )
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = avatar.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = avatar.defaultLens,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(avatar.accentHex),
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

        // Recent Local Creations
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Creaciones Recientes",
                    actionLabel = if (recentCreations.isNotEmpty()) "Galería →" else null,
                    onActionClick = if (recentCreations.isNotEmpty()) onNavigateGallery else null
                )
                if (recentCreations.isEmpty()) {
                    Surface(
                        color = LunaCardBg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, LunaBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = AccentIndigoLight,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Tu galería local está lista",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Genera una imagen, plan de vídeo o guion para guardarlo aquí automáticamente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recentCreations.take(6), key = { it.id }) { item ->
                            Surface(
                                onClick = onNavigateGallery,
                                shape = RoundedCornerShape(14.dp),
                                color = LunaCardBg,
                                border = BorderStroke(1.dp, LunaBorder),
                                modifier = Modifier.width(140.dp)
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 3f)
                                            .background(LunaInputBg),
                                        contentAlignment = Alignment.Center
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
                                        Surface(
                                            color = LunaDarkBg.copy(alpha = 0.8f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(6.dp)
                                        ) {
                                            Text(
                                                text = item.type,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                                color = AccentCyan,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.style,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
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
    }
}

@Composable
private fun ModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = LunaCardBg,
        border = BorderStroke(1.dp, LunaBorder),
        modifier = modifier
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
            if (badge != null) {
                Surface(
                    color = AccentAmber,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = LunaDarkBg,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(accent.copy(alpha = 0.14f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun Modifier.borderWithRadius(): Modifier =
    this.background(Color.Transparent, RoundedCornerShape(22.dp))
        .padding(0.dp)
        .let { m ->
            m.clip(RoundedCornerShape(22.dp))
        }
