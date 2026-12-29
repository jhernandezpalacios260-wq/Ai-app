package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.AiRepository
import com.example.data.local.CreationEntity
import com.example.data.local.LunaRepository
import com.example.data.local.SettingsRepository
import com.example.data.model.AspectRatioOption
import com.example.data.model.AvatarProfile
import com.example.data.model.CameraMotion
import com.example.data.model.CreationType
import com.example.data.model.DeviceTelemetry
import com.example.data.model.DirectorScript
import com.example.data.model.ImageLabTab
import com.example.data.model.StudioCatalog
import com.example.data.model.StudioSettings
import com.example.data.model.VideoPlan
import com.example.data.model.VisualStyle
import com.example.data.model.VoicePreset
import com.example.data.util.DeviceTelemetryReader
import com.example.data.util.MediaExporter
import com.example.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ImageLabState(
    val activeTab: ImageLabTab = ImageLabTab.TEXT_TO_IMAGE,
    val prompt: String = "Retrato cinematográfico en Tokio cyberpunk, luces de neón índigo y cian, lente 85mm",
    val selectedAvatar: AvatarProfile = StudioCatalog.avatars.first(),
    val selectedStyle: VisualStyle = VisualStyle.CINE,
    val selectedAspect: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val isEnhancing: Boolean = false,
    val isGenerating: Boolean = false,
    val previewBitmap: Bitmap? = null,
    val variationBitmaps: List<Bitmap> = emptyList(),
    val statusMessage: String? = null
)

data class VideoStudioState(
    val prompt: String = "Escena de estudio cinematográfica con contraluz de neón y niebla suave",
    val dialogue: String = "Bienvenidos a Luna AI Studio, donde cada fotograma cobra vida.",
    val selectedAvatar: AvatarProfile = StudioCatalog.avatars.first(),
    val selectedMotion: CameraMotion = CameraMotion.DOLLY_IN,
    val selectedVoice: VoicePreset = VoicePreset.ES_LATAM,
    val focalLengthMm: Int = 50,
    val durationSec: Int = 10,
    val fps: Int = 24,
    val isPlayingPreview: Boolean = true,
    val isGenerating: Boolean = false,
    val videoPlan: VideoPlan? = null,
    val statusMessage: String? = null
)

data class DirectorState(
    val idea: String = "Una cineasta descubre una señal de luz en un observatorio futurista",
    val selectedGenre: String = StudioCatalog.genres.first(),
    val selectedAvatar: AvatarProfile = StudioCatalog.avatars.first(),
    val shotCount: Int = 4,
    val isGenerating: Boolean = false,
    val script: DirectorScript? = null,
    val statusMessage: String? = null
)

class LunaStudioViewModel(
    private val app: Application,
    private val lunaRepository: LunaRepository,
    private val settingsRepository: SettingsRepository,
    private val aiRepository: AiRepository
) : AndroidViewModel(app) {

    val isLiveAiConnected: Boolean = aiRepository.isLiveAiConnected

    val creations: StateFlow<List<CreationEntity>> = lunaRepository.allCreations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<StudioSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioSettings())

    private val _imageLab = MutableStateFlow(ImageLabState())
    val imageLab: StateFlow<ImageLabState> = _imageLab.asStateFlow()

    private val _videoStudio = MutableStateFlow(VideoStudioState())
    val videoStudio: StateFlow<VideoStudioState> = _videoStudio.asStateFlow()

    private val _director = MutableStateFlow(DirectorState())
    val director: StateFlow<DirectorState> = _director.asStateFlow()

    private val _galleryFilter = MutableStateFlow<CreationType?>(null)
    val galleryFilter: StateFlow<CreationType?> = _galleryFilter.asStateFlow()

    private val _telemetry = MutableStateFlow(DeviceTelemetryReader.read(app))
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        generateImagePreview(saveIfAuto = false)
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    // --- Image Lab Actions ---
    fun setImageTab(tab: ImageLabTab) {
        _imageLab.update { it.copy(activeTab = tab) }
    }

    fun updateImagePrompt(value: String) {
        _imageLab.update { it.copy(prompt = value) }
    }

    fun selectImageAvatar(avatar: AvatarProfile) {
        _imageLab.update { it.copy(selectedAvatar = avatar) }
    }

    fun selectImageStyle(style: VisualStyle) {
        _imageLab.update { it.copy(selectedStyle = style) }
    }

    fun selectImageAspect(aspect: AspectRatioOption) {
        _imageLab.update { it.copy(selectedAspect = aspect) }
    }

    fun enhanceImagePrompt() {
        val state = _imageLab.value
        if (state.isEnhancing) return
        viewModelScope.launch {
            _imageLab.update { it.copy(isEnhancing = true) }
            val enhanced = aiRepository.enhancePrompt(
                prompt = state.prompt,
                style = state.selectedStyle,
                avatar = state.selectedAvatar
            )
            _imageLab.update {
                it.copy(
                    prompt = enhanced,
                    isEnhancing = false,
                    statusMessage = "Prompt optimizado con respuesta de ejemplo (requiere Firebase para Gemini en vivo)."
                )
            }
        }
    }

    fun generateImagePreview(saveIfAuto: Boolean = false) {
        val state = _imageLab.value
        if (state.isGenerating) return
        viewModelScope.launch {
            _imageLab.update { it.copy(isGenerating = true, statusMessage = null) }
            val useAvatar = state.activeTab != ImageLabTab.TEXT_TO_IMAGE || state.selectedAvatar.id != "nova"
            if (state.activeTab == ImageLabTab.VARIATIONS_4X) {
                val variations = (0..3).map { seed ->
                    MediaExporter.renderStyledComposite(
                        context = app,
                        avatar = state.selectedAvatar,
                        style = state.selectedStyle,
                        aspectRatio = state.selectedAspect,
                        prompt = state.prompt,
                        useAvatarPhoto = true,
                        variationSeed = seed,
                        addWatermark = settings.value.addWatermark
                    )
                }
                _imageLab.update {
                    it.copy(
                        isGenerating = false,
                        previewBitmap = variations.firstOrNull(),
                        variationBitmaps = variations,
                        statusMessage = "4 variaciones de vista previa listas (modo local de ejemplo)."
                    )
                }
            } else {
                val bitmap = MediaExporter.renderStyledComposite(
                    context = app,
                    avatar = state.selectedAvatar,
                    style = state.selectedStyle,
                    aspectRatio = state.selectedAspect,
                    prompt = state.prompt,
                    useAvatarPhoto = useAvatar,
                    variationSeed = 0,
                    addWatermark = settings.value.addWatermark
                )
                _imageLab.update {
                    it.copy(
                        isGenerating = false,
                        previewBitmap = bitmap,
                        variationBitmaps = emptyList(),
                        statusMessage = "Vista previa generada localmente (requiere Firebase AI Logic para IA en vivo)."
                    )
                }
                if (saveIfAuto && settings.value.autoSaveToGallery) {
                    saveCurrentImageToGallery()
                }
            }
        }
    }

    fun saveCurrentImageToGallery(variationIndex: Int? = null) {
        val state = _imageLab.value
        val bitmap = if (variationIndex != null) {
            state.variationBitmaps.getOrNull(variationIndex)
        } else {
            state.previewBitmap
        } ?: return

        viewModelScope.launch {
            val (localPath, publicUri) = MediaExporter.saveBitmapToInternalAndGallery(
                context = app,
                bitmap = bitmap,
                filePrefix = "luna_img_${state.selectedStyle.id.lowercase()}",
                exportToPublicGallery = true
            )
            lunaRepository.saveCreation(
                CreationEntity(
                    title = "${state.selectedAvatar.name} · ${state.selectedStyle.label}",
                    type = CreationType.IMAGE.name,
                    prompt = state.prompt,
                    style = state.selectedStyle.label,
                    aspectRatio = state.selectedAspect.id,
                    avatarId = state.selectedAvatar.id,
                    localUri = localPath,
                    metadataJson = "aspect=${state.selectedAspect.id};style=${state.selectedStyle.id}"
                )
            )
            _snackbarMessage.value = if (publicUri != null) {
                "Guardado en Galería Local y Pictures/LunaAI"
            } else {
                "Guardado en Galería Local de la app"
            }
        }
    }

    // --- Video Studio Actions ---
    fun updateVideoPrompt(value: String) = _videoStudio.update { it.copy(prompt = value) }
    fun updateVideoDialogue(value: String) = _videoStudio.update { it.copy(dialogue = value) }
    fun selectVideoAvatar(avatar: AvatarProfile) = _videoStudio.update {
        it.copy(selectedAvatar = avatar, selectedVoice = avatar.defaultVoice)
    }
    fun selectCameraMotion(motion: CameraMotion) = _videoStudio.update { it.copy(selectedMotion = motion) }
    fun selectVoicePreset(voice: VoicePreset) = _videoStudio.update { it.copy(selectedVoice = voice) }
    fun setFocalLength(mm: Int) = _videoStudio.update { it.copy(focalLengthMm = mm.coerceIn(16, 135)) }
    fun setVideoDuration(sec: Int) = _videoStudio.update { it.copy(durationSec = sec) }
    fun setVideoFps(fps: Int) = _videoStudio.update { it.copy(fps = fps) }
    fun toggleVideoPreview() = _videoStudio.update { it.copy(isPlayingPreview = !it.isPlayingPreview) }

    fun generateVideoPlanAndSave() {
        val state = _videoStudio.value
        if (state.isGenerating) return
        viewModelScope.launch {
            _videoStudio.update { it.copy(isGenerating = true, statusMessage = null) }
            val plan = aiRepository.prepareVideoPlan(
                prompt = state.prompt,
                motion = state.selectedMotion,
                focalLengthMm = state.focalLengthMm,
                voice = state.selectedVoice,
                dialogue = state.dialogue,
                durationSec = state.durationSec,
                fps = state.fps,
                avatar = state.selectedAvatar
            )
            val poster = MediaExporter.renderStyledComposite(
                context = app,
                avatar = state.selectedAvatar,
                style = VisualStyle.CINE,
                aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
                prompt = "${state.selectedMotion.label} · ${state.focalLengthMm}mm · ${state.durationSec}s",
                useAvatarPhoto = true,
                addWatermark = settings.value.addWatermark
            )
            val (localPath, _) = MediaExporter.saveBitmapToInternalAndGallery(
                context = app,
                bitmap = poster,
                filePrefix = "luna_vid_plan",
                exportToPublicGallery = false
            )
            lunaRepository.saveCreation(
                CreationEntity(
                    title = plan.title,
                    type = CreationType.VIDEO.name,
                    prompt = state.prompt,
                    style = "${state.selectedMotion.label} · ${state.focalLengthMm}mm",
                    aspectRatio = "16:9",
                    avatarId = state.selectedAvatar.id,
                    localUri = localPath,
                    metadataJson = "voice=${state.selectedVoice.label};fps=${state.fps};dur=${state.durationSec}s"
                )
            )
            _videoStudio.update {
                it.copy(
                    isGenerating = false,
                    videoPlan = plan,
                    statusMessage = "Proyecto de vídeo guardado en Galería Local (plan de ejemplo)."
                )
            }
            _snackbarMessage.value = "Plan de vídeo guardado en Galería Local"
        }
    }

    // --- AI Director Actions ---
    fun updateDirectorIdea(value: String) = _director.update { it.copy(idea = value) }
    fun selectDirectorGenre(genre: String) = _director.update { it.copy(selectedGenre = genre) }
    fun selectDirectorAvatar(avatar: AvatarProfile) = _director.update { it.copy(selectedAvatar = avatar) }
    fun setDirectorShotCount(count: Int) = _director.update { it.copy(shotCount = count.coerceIn(2, 5)) }

    fun generateDirectorScript() {
        val state = _director.value
        if (state.isGenerating) return
        viewModelScope.launch {
            _director.update { it.copy(isGenerating = true, statusMessage = null) }
            val script = aiRepository.generateDirectorScript(
                idea = state.idea,
                genre = state.selectedGenre,
                shotCount = state.shotCount,
                avatar = state.selectedAvatar
            )
            _director.update {
                it.copy(
                    isGenerating = false,
                    script = script,
                    statusMessage = "Guion de ejemplo generado (${script.shots.size} tomas)."
                )
            }
        }
    }

    fun saveDirectorScriptToGallery() {
        val script = _director.value.script ?: return
        val avatar = _director.value.selectedAvatar
        viewModelScope.launch {
            lunaRepository.saveCreation(
                CreationEntity(
                    title = script.title,
                    type = CreationType.SCRIPT.name,
                    prompt = script.synopsis,
                    style = "${script.shots.size} tomas · ${script.genre}",
                    aspectRatio = "16:9",
                    avatarId = avatar.id,
                    metadataJson = script.shots.joinToString("\n") { s ->
                        "Toma ${s.number}: ${s.title} (${s.lens}, ${s.durationSec}s) — ${s.voiceover}"
                    }
                )
            )
            _snackbarMessage.value = "Guion guardado en Galería Local"
        }
    }

    fun sendShotToImageLab(prompt: String) {
        _imageLab.update {
            it.copy(
                prompt = prompt,
                selectedAvatar = _director.value.selectedAvatar,
                activeTab = ImageLabTab.AVATAR_PROMPT
            )
        }
    }

    fun sendShotToVideoStudio(prompt: String, voiceover: String, motion: CameraMotion) {
        _videoStudio.update {
            it.copy(
                prompt = prompt,
                dialogue = voiceover,
                selectedAvatar = _director.value.selectedAvatar,
                selectedMotion = motion
            )
        }
    }

    // --- Avatar Shortcuts ---
    fun useAvatarInImageLab(avatar: AvatarProfile) {
        _imageLab.update { it.copy(selectedAvatar = avatar, activeTab = ImageLabTab.AVATAR_PROMPT) }
    }

    fun useAvatarInVideoStudio(avatar: AvatarProfile) {
        _videoStudio.update { it.copy(selectedAvatar = avatar, selectedVoice = avatar.defaultVoice) }
    }

    // --- Gallery Actions ---
    fun setGalleryFilter(type: CreationType?) {
        _galleryFilter.value = type
    }

    fun deleteCreation(id: Long) {
        viewModelScope.launch {
            lunaRepository.deleteCreation(id)
            _snackbarMessage.value = "Elemento eliminado de Galería Local"
        }
    }

    fun clearGallery() {
        viewModelScope.launch {
            lunaRepository.clearAll()
            _snackbarMessage.value = "Galería Local limpiada"
        }
    }

    // --- Telemetry & Settings ---
    fun refreshTelemetry() {
        _telemetry.value = DeviceTelemetryReader.read(app)
    }

    fun setDefaultAspectRatio(aspect: AspectRatioOption) {
        viewModelScope.launch {
            settingsRepository.setDefaultAspectRatio(aspect)
            _imageLab.update { it.copy(selectedAspect = aspect) }
        }
    }

    fun setExportQuality(quality: String) {
        viewModelScope.launch { settingsRepository.setExportQuality(quality) }
    }

    fun setAddWatermark(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAddWatermark(enabled) }
    }

    fun setAutoSaveToGallery(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoSaveToGallery(enabled) }
    }

    fun setHyperOsTurbo(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHyperOsTurbo(enabled) }
    }

    companion object {
        fun provideFactory(
            app: Application,
            container: AppContainer
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LunaStudioViewModel(
                    app = app,
                    lunaRepository = container.lunaRepository,
                    settingsRepository = container.settingsRepository,
                    aiRepository = container.aiRepository
                )
            }
        }
    }
}
