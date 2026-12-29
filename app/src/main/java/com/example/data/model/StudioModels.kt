package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class CreationType(val label: String) {
    IMAGE("Imagen"),
    VIDEO("Vídeo"),
    SCRIPT("Guion")
}

enum class ImageLabTab(val label: String) {
    TEXT_TO_IMAGE("Texto a Imagen"),
    AVATAR_PROMPT("Avatar + Prompt"),
    VARIATIONS_4X("Variaciones 4x")
}

enum class VisualStyle(
    val id: String,
    val label: String,
    val promptSuffix: String,
    val saturation: Float,
    val contrast: Float,
    val tintHex: Long
) {
    REAL("Real", "Realista", "fotografía hiperrealista 8k, textura natural de piel, lente 85mm f/1.4", 1.05f, 1.08f, 0x1A6366F1),
    CINE("Cine", "Cine 8K", "iluminación anamórfica cinematográfica, gradación teal y magenta, profundidad de campo", 1.18f, 1.18f, 0x2606B6D4),
    NATURAL("Natural", "Natural", "luz natural suave, atmósfera orgánica, grano sutil de película 35mm", 0.96f, 1.02f, 0x14F59E0B),
    SURREAL("Surreal", "Surreal", "estética onírica futurista, luces volumétricas etéreas, composición artística", 1.32f, 1.15f, 0x2B8B5CF6),
    ANIME("Anime", "Anime 3D", "render 3D estilizado de alta gama, iluminación de contorno brillante, color vibrante", 1.38f, 1.12f, 0x26EC4899)
}

enum class AspectRatioOption(
    val id: String,
    val label: String,
    val ratio: Float,
    val widthPx: Int,
    val heightPx: Int
) {
    PORTRAIT_9_16("9:16", "9:16 (Vert)", 9f / 16f, 720, 1280),
    LANDSCAPE_16_9("16:9", "16:9 (Horiz)", 16f / 9f, 1280, 720),
    SQUARE_1_1("1:1", "1:1 (Cuad)", 1f, 1024, 1024),
    PHOTO_4_3("4:3", "4:3 (Foto)", 4f / 3f, 1024, 768)
}

enum class CameraMotion(val id: String, val label: String, val description: String) {
    DOLLY_IN("dolly_in", "Dolly In", "Acercamiento suave al sujeto"),
    PAN_LEFT("pan_left", "Paneo Izq", "Desplazamiento lateral continuo"),
    ORBIT_3D("orbit_3d", "Órbita 3D", "Rotación envolvente paralaje"),
    CRANE_UP("crane_up", "Grúa Eleva", "Ascenso cinematográfico épico"),
    HANDHELD("handheld", "Cámara Mano", "Micro-vibración orgánica realista")
}

enum class VoicePreset(val id: String, val label: String, val tone: String) {
    ES_LATAM("es_latam", "ES-Latam", "Cálida y narrativa"),
    ES_ESPANA("es_es", "ES-España", "Estudio documental"),
    NARRADOR_CINE("narrador", "Narrador Cine", "Grave y épica"),
    CYBER_SYNTH("cyber", "Cyber Synth", "Futurista cristalina")
}

data class AvatarProfile(
    val id: String,
    val name: String,
    val role: String,
    val description: String,
    val lightingProfile: String,
    val defaultLens: String,
    val defaultVoice: VoicePreset,
    val tags: List<String>,
    @DrawableRes val imageRes: Int,
    val accentHex: Long
)

object StudioCatalog {
    val avatars: List<AvatarProfile> = listOf(
        AvatarProfile(
            id = "luna",
            name = "Luna",
            role = "Modelo Principal · Atelier Sci-Fi",
            description = "Personaje 100% sintético de retrato editorial con iluminación de contorno índigo y cian.",
            lightingProfile = "Rim índigo + cian suave",
            defaultLens = "85mm f/1.4",
            defaultVoice = VoicePreset.ES_LATAM,
            tags = listOf("Editorial", "Neon", "Retrato"),
            imageRes = R.drawable.img_avatar_luna,
            accentHex = 0xFF6366F1
        ),
        AvatarProfile(
            id = "kael",
            name = "Kael",
            role = "Director · Cyberpunk Noir",
            description = "Modelo ficticio masculino diseñado para escenas nocturnas bajo lluvia con reflejos anamórficos.",
            lightingProfile = "Teal & ámbar urbano",
            defaultLens = "50mm Anamórfico",
            defaultVoice = VoicePreset.NARRADOR_CINE,
            tags = listOf("Noir", "Acción", "Tokio"),
            imageRes = R.drawable.img_avatar_kael,
            accentHex = 0xFF06B6D4
        ),
        AvatarProfile(
            id = "sora",
            name = "Sora",
            role = "Exploradora · Aurora Orbital",
            description = "Personaje ficticio etéreo para narrativas espaciales, ciencia ficción limpia y planos poéticos.",
            lightingProfile = "Aurora violeta crepuscular",
            defaultLens = "85mm Prime",
            defaultVoice = VoicePreset.ES_ESPANA,
            tags = listOf("Sci-Fi", "Etéreo", "4K"),
            imageRes = R.drawable.img_avatar_sora,
            accentHex = 0xFF8B5CF6
        ),
        AvatarProfile(
            id = "nova",
            name = "Nova",
            role = "Host · Estudio Cine",
            description = "Identidad sintética orientada a presentaciones tecnológicas, lip-sync y formatos verticales.",
            lightingProfile = "Key softbox + halo cian",
            defaultLens = "35mm Cine",
            defaultVoice = VoicePreset.CYBER_SYNTH,
            tags = listOf("Lip-Sync", "Vertical", "Tech"),
            imageRes = R.drawable.img_hero_studio,
            accentHex = 0xFF22C55E
        )
    )

    val genres = listOf("Sci-Fi", "Cyberpunk", "Documental", "Comercial", "Drama Noir", "Fantasía")

    fun avatarById(id: String): AvatarProfile =
        avatars.firstOrNull { it.id == id } ?: avatars.first()
}

data class DirectorShot(
    val number: Int,
    val title: String,
    val cameraAngle: String,
    val lens: String,
    val lighting: String,
    val visualPrompt: String,
    val voiceover: String,
    val durationSec: Int,
    val motion: CameraMotion
)

data class DirectorScript(
    val title: String,
    val genre: String,
    val synopsis: String,
    val shots: List<DirectorShot>,
    val isSamplePlaceholder: Boolean = true
)

data class VideoPlan(
    val title: String,
    val summary: String,
    val motion: CameraMotion,
    val focalLengthMm: Int,
    val voice: VoicePreset,
    val dialogue: String,
    val durationSec: Int,
    val fps: Int,
    val isSamplePlaceholder: Boolean = true
)

data class StudioSettings(
    val defaultAspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val exportQuality: String = "4K UHD",
    val addWatermark: Boolean = true,
    val autoSaveToGallery: Boolean = true,
    val hyperOsTurboEnabled: Boolean = true
)

data class DeviceTelemetry(
    val deviceModel: String,
    val androidVersion: String,
    val sdkInt: Int,
    val cpuCores: Int,
    val usedRamMb: Long,
    val totalRamMb: Long,
    val availableStorageGb: Double,
    val totalStorageGb: Double,
    val thermalStatusLabel: String,
    val isLowMemory: Boolean
)
