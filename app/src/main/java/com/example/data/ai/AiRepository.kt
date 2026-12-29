package com.example.data.ai

import com.example.data.model.AspectRatioOption
import com.example.data.model.AvatarProfile
import com.example.data.model.CameraMotion
import com.example.data.model.DirectorScript
import com.example.data.model.DirectorShot
import com.example.data.model.VideoPlan
import com.example.data.model.VisualStyle
import com.example.data.model.VoicePreset
import kotlinx.coroutines.delay

/**
 * Unified AI capability contract.
 * Currently backed by [PlaceholderAiRepository] because Firebase AI Logic was declined.
 * Connect this interface to Firebase.ai to enable live Gemini inference.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean

    suspend fun enhancePrompt(
        prompt: String,
        style: VisualStyle,
        avatar: AvatarProfile
    ): String

    suspend fun generateDirectorScript(
        idea: String,
        genre: String,
        shotCount: Int,
        avatar: AvatarProfile
    ): DirectorScript

    suspend fun prepareVideoPlan(
        prompt: String,
        motion: CameraMotion,
        focalLengthMm: Int,
        voice: VoicePreset,
        dialogue: String,
        durationSec: Int,
        fps: Int,
        avatar: AvatarProfile
    ): VideoPlan
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun enhancePrompt(
        prompt: String,
        style: VisualStyle,
        avatar: AvatarProfile
    ): String {
        delay(350)
        val base = prompt.trim().ifEmpty {
            "Retrato cinematográfico de ${avatar.name} en un estudio oscuro con reflejos de neón"
        }
        return "[Ejemplo · requiere Firebase] $base, con ${avatar.lightingProfile}, capturado en ${avatar.defaultLens}, ${style.promptSuffix}, composición equilibrada, alto rango dinámico."
    }

    override suspend fun generateDirectorScript(
        idea: String,
        genre: String,
        shotCount: Int,
        avatar: AvatarProfile
    ): DirectorScript {
        delay(450)
        val cleanIdea = idea.trim().ifEmpty { "Un encuentro nocturno bajo luces de neón" }
        val count = shotCount.coerceIn(2, 5)
        val shotTemplates = listOf(
            DirectorShot(
                number = 1,
                title = "Plano de Establecimiento",
                cameraAngle = "Gran angular cenital descendente",
                lens = "24mm Anamórfico f/2.0",
                lighting = "Contraluz azul profundo con niebla volumétrica",
                visualPrompt = "Escena inicial ($genre) basada en: $cleanIdea. Ciudad y estudio en penumbra, destellos índigo y cian.",
                voiceover = "En la quietud antes del cambio, cada luz cuenta una historia.",
                durationSec = 5,
                motion = CameraMotion.CRANE_UP
            ),
            DirectorShot(
                number = 2,
                title = "Revelación del Protagonista",
                cameraAngle = "Plano medio frontal a nivel de ojos",
                lens = avatar.defaultLens,
                lighting = avatar.lightingProfile,
                visualPrompt = "${avatar.name} avanza lentamente hacia cámara mientras reacciona a '$cleanIdea'. Enfoque selectivo en la mirada.",
                voiceover = "No buscábamos una respuesta fácil, sino el momento exacto.",
                durationSec = 6,
                motion = CameraMotion.DOLLY_IN
            ),
            DirectorShot(
                number = 3,
                title = "Detalle & Atmósfera",
                cameraAngle = "Primer plano lateral en movimiento",
                lens = "50mm Macro f/1.8",
                lighting = "Reflejos especulares magenta y cian sobre superficies oscuras",
                visualPrompt = "Detalle cinematográfico relacionado con '$cleanIdea', partículas suspendidas y bokeh circular.",
                voiceover = "Cada fotograma conserva el pulso de la escena.",
                durationSec = 4,
                motion = CameraMotion.PAN_LEFT
            ),
            DirectorShot(
                number = 4,
                title = "Giro Orbital",
                cameraAngle = "Órbita 180° alrededor del sujeto",
                lens = "35mm Cine f/1.4",
                lighting = "Contraste dramático rim light violeta",
                visualPrompt = "Cámara girando en torno a ${avatar.name} en el clímax de '$cleanIdea', estelas de luz sutiles.",
                voiceover = "Cuando cambia la perspectiva, todo cobra sentido.",
                durationSec = 5,
                motion = CameraMotion.ORBIT_3D
            ),
            DirectorShot(
                number = 5,
                title = "Cierre Cinematográfico",
                cameraAngle = "Alejamiento lento con desenfoque progresivo",
                lens = "85mm Prime f/1.2",
                lighting = "Degradado nocturno con halo de luz fría",
                visualPrompt = "Plano final poético de ${avatar.name} mirando al horizonte tras '$cleanIdea'.",
                voiceover = "El resto comienza justo cuando se apagan las luces.",
                durationSec = 5,
                motion = CameraMotion.HANDHELD
            )
        )

        return DirectorScript(
            title = "Guion de ejemplo · $genre",
            genre = genre,
            synopsis = "Estructura de muestra de $count tomas basada en \"$cleanIdea\". Activa Firebase AI Logic para generar guiones originales con Gemini.",
            shots = shotTemplates.take(count),
            isSamplePlaceholder = true
        )
    }

    override suspend fun prepareVideoPlan(
        prompt: String,
        motion: CameraMotion,
        focalLengthMm: Int,
        voice: VoicePreset,
        dialogue: String,
        durationSec: Int,
        fps: Int,
        avatar: AvatarProfile
    ): VideoPlan {
        delay(350)
        val cleanPrompt = prompt.trim().ifEmpty { "Escena de estudio con ${avatar.name}" }
        return VideoPlan(
            title = "Previsualización · ${avatar.name} (${durationSec}s)",
            summary = "Plan local de muestra: \"$cleanPrompt\" con ${motion.label}, óptica ${focalLengthMm}mm a $fps FPS y perfil de voz ${voice.label}. Requiere Firebase AI Logic para generación cloud.",
            motion = motion,
            focalLengthMm = focalLengthMm,
            voice = voice,
            dialogue = dialogue.ifBlank { "Bienvenidos a Luna AI Studio. Vista previa de cámara ${motion.label}." },
            durationSec = durationSec,
            fps = fps,
            isSamplePlaceholder = true
        )
    }
}
