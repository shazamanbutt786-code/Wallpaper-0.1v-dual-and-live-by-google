package com.example.viewmodel

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdMobManager
import com.example.data.UserRepository
import com.example.data.WallpaperCatalog
import com.example.model.AspectRatioOption
import com.example.model.BorderFrameStyle
import com.example.model.EditorState
import com.example.model.EditorToolTab
import com.example.model.FilterPreset
import com.example.model.SavedStudioEdit
import com.example.wallpaper.WallpaperApplier
import com.example.wallpaper.WallpaperBitmapRenderer
import com.example.wallpaper.WallpaperTarget
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditorViewModel(
    private val repository: UserRepository?,
    private val adMobManager: AdMobManager,
    private val currentUserId: String?
) : ViewModel() {

    private val _editorState = MutableStateFlow(EditorState())
    val editorState: StateFlow<EditorState> = _editorState.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun loadWallpaper(wallpaperId: String) {
        _editorState.value = EditorState(sourceWallpaperId = wallpaperId, customImageUri = null)
    }

    fun loadCustomPhoto(uri: Uri) {
        _editorState.value = EditorState(sourceWallpaperId = "custom_photo", customImageUri = uri)
    }

    fun loadSavedPreset(edit: SavedStudioEdit) {
        val filter = FilterPreset.entries.firstOrNull { it.label == edit.filterName } ?: FilterPreset.ORIGINAL
        val ratio = AspectRatioOption.entries.firstOrNull { it.label == edit.aspectRatio } ?: AspectRatioOption.RATIO_9_16
        val border = BorderFrameStyle.entries.firstOrNull { it.firestoreKey == edit.borderStyle } ?: BorderFrameStyle.NONE
        _editorState.value = EditorState(
            sourceWallpaperId = edit.baseWallpaperId,
            customImageUri = null,
            filterPreset = filter,
            exposure = edit.exposure.toFloat().coerceIn(-1f, 1f),
            contrast = edit.contrast.toFloat().coerceIn(0.5f, 2f),
            saturation = edit.saturation.toFloat().coerceIn(0f, 2f),
            blurRadius = edit.blurRadius.toFloat().coerceIn(0f, 30f),
            aspectRatio = ratio,
            rotationDeg = edit.rotationDeg.toInt(),
            overlayText = edit.overlayText.orEmpty(),
            borderStyle = border
        )
    }

    fun selectTab(tab: EditorToolTab) = _editorState.update { it.copy(activeTab = tab) }
    fun selectFilter(preset: FilterPreset) = _editorState.update { it.copy(filterPreset = preset) }
    fun setExposure(value: Float) = _editorState.update { it.copy(exposure = value.coerceIn(-1f, 1f)) }
    fun setContrast(value: Float) = _editorState.update { it.copy(contrast = value.coerceIn(0.5f, 2f)) }
    fun setSaturation(value: Float) = _editorState.update { it.copy(saturation = value.coerceIn(0f, 2f)) }
    fun setBlurRadius(value: Float) = _editorState.update { it.copy(blurRadius = value.coerceIn(0f, 30f)) }
    fun selectAspectRatio(option: AspectRatioOption) = _editorState.update { it.copy(aspectRatio = option) }

    fun rotate90() = _editorState.update {
        it.copy(rotationDeg = (it.rotationDeg + 90) % 360)
    }

    fun toggleFlipHorizontal() = _editorState.update {
        it.copy(flipHorizontal = !it.flipHorizontal)
    }

    fun setOverlayText(text: String) = _editorState.update {
        it.copy(overlayText = text.take(80))
    }

    fun setOverlayColor(hex: Long) = _editorState.update {
        it.copy(overlayTextColorHex = hex)
    }

    fun setOverlayTextSize(sizeSp: Float) = _editorState.update {
        it.copy(overlayTextSizeSp = sizeSp.coerceIn(14f, 44f))
    }

    fun moveOverlay(deltaXFraction: Float, deltaYFraction: Float) = _editorState.update {
        val rawX = (it.overlayOffsetXFraction + deltaXFraction).coerceIn(-0.38f, 0.38f)
        val rawY = (it.overlayOffsetYFraction + deltaYFraction).coerceIn(-0.4f, 0.4f)
        val snappedX = if (kotlin.math.abs(rawX) < 0.025f) 0f else rawX
        it.copy(overlayOffsetXFraction = snappedX, overlayOffsetYFraction = rawY)
    }

    fun toggleOverlayBackdrop() = _editorState.update {
        it.copy(overlayBackdropPill = !it.overlayBackdropPill)
    }

    fun selectBorderStyle(style: BorderFrameStyle) = _editorState.update {
        it.copy(borderStyle = style)
    }

    fun resetEdits() {
        val current = _editorState.value
        _editorState.value = EditorState(
            sourceWallpaperId = current.sourceWallpaperId,
            customImageUri = current.customImageUri,
            activeTab = current.activeTab
        )
    }

    fun savePresetToCloud(title: String) {
        if (_isExporting.value) return
        val repo = repository
        val uid = currentUserId
        if (repo == null || uid == null) {
            viewModelScope.launch {
                _events.emit("Sign in with Google on Profile to save presets to the cloud.")
            }
            return
        }
        viewModelScope.launch {
            _isExporting.value = true
            val result = repo.saveStudioEdit(uid, title, _editorState.value)
            _isExporting.value = false
            result.onSuccess {
                _events.emit("Studio preset saved to your cloud profile.")
            }.onFailure {
                _events.emit(it.localizedMessage ?: "Unable to save preset.")
            }
        }
    }

    fun applyEditedWallpaper(context: Context, activity: Activity?, target: WallpaperTarget) {
        if (_isExporting.value) return
        viewModelScope.launch {
            _isExporting.value = true
            val state = _editorState.value
            val artSource = WallpaperCatalog.findById(state.sourceWallpaperId)?.artSource
            val base = WallpaperBitmapRenderer.renderBaseBitmap(context, artSource, state.customImageUri)
            val edited = WallpaperBitmapRenderer.renderEditedBitmap(base, state)
            val applyResult = WallpaperApplier.applyBitmapWallpaper(context, edited, target)
            _isExporting.value = false
            applyResult.onSuccess { msg ->
                val repo = repository
                val uid = currentUserId
                if (repo != null && uid != null) {
                    repo.recordWallpaperApplied(uid)
                }
                _events.emit(msg)
                activity?.let { adMobManager.maybeShowInterstitial(it) }
            }.onFailure {
                _events.emit(it.localizedMessage ?: "Failed to apply edited wallpaper.")
            }
        }
    }

    fun exportEditedToGallery(context: Context) {
        if (_isExporting.value) return
        viewModelScope.launch {
            _isExporting.value = true
            val state = _editorState.value
            val artSource = WallpaperCatalog.findById(state.sourceWallpaperId)?.artSource
            val base = WallpaperBitmapRenderer.renderBaseBitmap(context, artSource, state.customImageUri)
            val edited = WallpaperBitmapRenderer.renderEditedBitmap(base, state)
            val title = WallpaperCatalog.findById(state.sourceWallpaperId)?.title ?: "Studio_Edit"
            val result = WallpaperBitmapRenderer.saveBitmapToGallery(context, edited, title)
            _isExporting.value = false
            result.onSuccess { msg -> _events.emit(msg) }
                .onFailure { _events.emit(it.localizedMessage ?: "Export failed.") }
        }
    }
}
