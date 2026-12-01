package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WallpaperCatalog
import com.example.model.AspectRatioOption
import com.example.model.BorderFrameStyle
import com.example.model.EditorState
import com.example.model.EditorToolTab
import com.example.model.FilterPreset
import com.example.model.WallpaperKind
import com.example.ui.components.ApplyWallpaperBottomSheet
import com.example.ui.components.WallpaperArtView
import com.example.ui.theme.ElectricCyan
import com.example.wallpaper.WallpaperBitmapRenderer
import com.example.wallpaper.WallpaperTarget
import kotlin.math.abs

private enum class AdjustMetric(val label: String, val range: ClosedFloatingPointRange<Float>, val defaultVal: Float) {
    EXPOSURE("Exposure", -0.8f..0.8f, 0.0f),
    CONTRAST("Contrast", 0.5f..1.8f, 1.0f),
    SATURATION("Saturation", 0.0f..2.0f, 1.0f),
    BLUR("Blur", 0f..24f, 0.0f)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioEditorScreen(
    state: EditorState,
    isExporting: Boolean,
    onSelectTab: (EditorToolTab) -> Unit,
    onSelectBaseWallpaper: (String) -> Unit,
    onImportCustomPhoto: (android.net.Uri) -> Unit,
    onSelectFilter: (FilterPreset) -> Unit,
    onExposureChange: (Float) -> Unit,
    onContrastChange: (Float) -> Unit,
    onSaturationChange: (Float) -> Unit,
    onBlurChange: (Float) -> Unit,
    onAspectRatioChange: (AspectRatioOption) -> Unit,
    onRotate90: () -> Unit,
    onFlipHorizontal: () -> Unit,
    onOverlayTextChange: (String) -> Unit,
    onOverlayColorChange: (Long) -> Unit,
    onOverlayTextSizeChange: (Float) -> Unit,
    onMoveOverlay: (Float, Float) -> Unit,
    onToggleOverlayBackdrop: () -> Unit,
    onBorderStyleChange: (BorderFrameStyle) -> Unit,
    onReset: () -> Unit,
    onSavePreset: (String) -> Unit,
    onApplyWallpaper: (WallpaperTarget) -> Unit,
    onExportGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) onImportCustomPhoto(uri) }
    )

    var showSaveDialog by remember { mutableStateOf(false) }
    var showApplySheet by remember { mutableStateOf(false) }
    var showTemplatePicker by remember { mutableStateOf(false) }
    var isComparingOriginal by remember { mutableStateOf(false) }
    var activeAdjustMetric by remember { mutableStateOf(AdjustMetric.EXPOSURE) }

    val sourceArt = remember(state.sourceWallpaperId) {
        WallpaperCatalog.findById(state.sourceWallpaperId)?.artSource
            ?: WallpaperCatalog.items.first().artSource
    }

    val composeColorFilter = remember(
        state.filterPreset,
        state.exposure,
        state.contrast,
        state.saturation,
        isComparingOriginal
    ) {
        if (isComparingOriginal) {
            null
        } else {
            val androidMatrix = WallpaperBitmapRenderer.buildColorMatrix(state)
            ColorFilter.colorMatrix(ColorMatrix(androidMatrix.array))
        }
    }

    val editableTemplates = remember {
        WallpaperCatalog.items.filter { it.kind != WallpaperKind.LIVE }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Studio Toolbar
        Row(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedButton(
                    onClick = { showTemplatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("studio_base_picker_button")
                ) {
                    Icon(Icons.Rounded.Collections, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Base", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("studio_import_photo_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Photo", style = MaterialTheme.typography.labelLarge)
                }
                // Hold-to-Compare Before/After button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isComparingOriginal) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surface
                        )
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isComparingOriginal = true
                                    tryAwaitRelease()
                                    isComparingOriginal = false
                                }
                            )
                        }
                        .testTag("studio_compare_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Compare,
                        contentDescription = "Hold to compare original",
                        tint = if (isComparingOriginal) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("studio_reset_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset edits")
                }
                IconButton(
                    onClick = { showSaveDialog = true },
                    modifier = Modifier.testTag("studio_save_preset_button")
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save preset to cloud")
                }
            }

            Button(
                onClick = { showApplySheet = true },
                enabled = !isExporting,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("studio_export_apply_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(if (isExporting) "Rendering..." else "Use")
            }
        }

        // Expanded Live Non-Destructive Preview Canvas (~65% viewport)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val frameModifier = if (!isComparingOriginal && state.borderStyle != BorderFrameStyle.NONE) {
                Modifier.border(
                    width = state.borderWidthDp.dp,
                    brush = Brush.linearGradient(
                        listOf(Color(state.borderStyle.startColorHex), Color(state.borderStyle.endColorHex))
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
            } else {
                Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxHeight(0.96f)
                    .aspectRatio(state.aspectRatio.ratioValue, matchHeightConstraintsFirst = true)
                    .clip(RoundedCornerShape(22.dp))
                    .then(frameModifier)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onMoveOverlay(dragAmount.x / 520f, dragAmount.y / 800f)
                        }
                    }
            ) {
                WallpaperArtView(
                    artSource = sourceArt,
                    customImageUri = state.customImageUri,
                    colorFilter = composeColorFilter,
                    blurRadiusDp = if (isComparingOriginal) 0f else state.blurRadius,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!isComparingOriginal) {
                                rotationZ = state.rotationDeg.toFloat()
                                scaleX = if (state.flipHorizontal) -1f else 1f
                            }
                        }
                )

                // Tint wash matching filter preset
                val tintHex = state.filterPreset.tintColorHex
                if (!isComparingOriginal && tintHex != null && state.filterPreset.tintAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(tintHex).copy(alpha = state.filterPreset.tintAlpha))
                    )
                }

                // Center alignment guide when text is snapped to X = 0
                if (!isComparingOriginal && state.overlayText.isNotBlank() && abs(state.overlayOffsetXFraction) < 0.005f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .width(1.dp)
                            .fillMaxHeight(0.28f)
                            .background(ElectricCyan.copy(alpha = 0.25f))
                    )
                }

                // Floating canvas metadata pill (Aspect Ratio + Rotation or Original Compare indicator)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xB8090B10))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when {
                            isComparingOriginal -> "ORIGINAL"
                            state.rotationDeg != 0 -> "${state.aspectRatio.label} • ${state.rotationDeg}°"
                            else -> state.aspectRatio.label
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isComparingOriginal) ElectricCyan else Color.White
                    )
                }

                // Live 2-Axis Draggable Text Overlay Preview
                if (!isComparingOriginal && state.overlayText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val textModifier = Modifier
                            .graphicsLayer {
                                translationX = state.overlayOffsetXFraction * 280f
                                translationY = state.overlayOffsetYFraction * 360f
                            }
                            .then(
                                if (state.overlayBackdropPill) {
                                    Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xAA090B10))
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                } else {
                                    Modifier
                                }
                            )
                        Text(
                            text = state.overlayText,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = state.overlayTextSizeSp.sp,
                                fontWeight = FontWeight.Bold,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.7f),
                                    blurRadius = 10f
                                )
                            ),
                            color = Color(state.overlayTextColorHex),
                            modifier = textModifier
                        )
                    }
                }
            }
        }

        // Compact Bottom Studio Controls Sheet
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                TabRow(
                    selectedTabIndex = EditorToolTab.entries.indexOf(state.activeTab),
                    containerColor = Color.Transparent
                ) {
                    EditorToolTab.entries.forEach { tab ->
                        val icon = when (tab) {
                            EditorToolTab.FILTERS -> Icons.Rounded.AutoFixHigh
                            EditorToolTab.ADJUST -> Icons.Rounded.Tune
                            EditorToolTab.CROP_FRAME -> Icons.Rounded.Crop
                            EditorToolTab.TEXT_BORDER -> Icons.Rounded.TextFields
                        }
                        Tab(
                            selected = state.activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            text = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
                            icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("editor_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                AnimatedContent(
                    targetState = state.activeTab,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                    label = "studio_tab_content",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) { activeTab ->
                    when (activeTab) {
                        EditorToolTab.FILTERS -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(FilterPreset.entries) { preset ->
                                    val selected = state.filterPreset == preset
                                    val swatchColor = preset.tintColorHex?.let { Color(it) }
                                        ?: if (preset.saturationMult < 0.2f) Color(0xFF94A3B8) else MaterialTheme.colorScheme.primary
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectFilter(preset) },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(swatchColor)
                                                    .border(
                                                        width = 1.dp,
                                                        color = Color.White.copy(alpha = 0.6f),
                                                        shape = CircleShape
                                                    )
                                            )
                                        },
                                        label = { Text(preset.label) },
                                        modifier = Modifier.testTag("filter_preset_${preset.label.lowercase()}")
                                    )
                                }
                            }
                        }

                        // Lightroom-style single active slider + metric pills
                        EditorToolTab.ADJUST -> {
                            val activeValue = when (activeAdjustMetric) {
                                AdjustMetric.EXPOSURE -> state.exposure
                                AdjustMetric.CONTRAST -> state.contrast
                                AdjustMetric.SATURATION -> state.saturation
                                AdjustMetric.BLUR -> state.blurRadius
                            }
                            val onMetricChange: (Float) -> Unit = when (activeAdjustMetric) {
                                AdjustMetric.EXPOSURE -> onExposureChange
                                AdjustMetric.CONTRAST -> onContrastChange
                                AdjustMetric.SATURATION -> onSaturationChange
                                AdjustMetric.BLUR -> onBlurChange
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(AdjustMetric.entries) { metric ->
                                        val isSelected = activeAdjustMetric == metric
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { activeAdjustMetric = metric },
                                            label = { Text(metric.label) },
                                            modifier = Modifier.testTag("adjust_metric_${metric.name.lowercase()}")
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Slider(
                                        value = activeValue,
                                        onValueChange = onMetricChange,
                                        valueRange = activeAdjustMetric.range,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("slider_${activeAdjustMetric.name.lowercase()}")
                                    )
                                    Text(
                                        text = String.format("%.1f", activeValue),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.width(38.dp)
                                    )
                                    TextButton(
                                        onClick = { onMetricChange(activeAdjustMetric.defaultVal) },
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("Reset")
                                    }
                                }
                            }
                        }

                        EditorToolTab.CROP_FRAME -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(AspectRatioOption.entries) { ratio ->
                                        FilterChip(
                                            selected = state.aspectRatio == ratio,
                                            onClick = { onAspectRatioChange(ratio) },
                                            label = { Text(ratio.label) },
                                            modifier = Modifier.testTag("ratio_chip_${ratio.label}")
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = onRotate90,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("studio_rotate_button")
                                    ) {
                                        Icon(Icons.Rounded.RotateRight, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Rotate ${state.rotationDeg}°")
                                    }
                                    OutlinedButton(
                                        onClick = onFlipHorizontal,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("studio_flip_button")
                                    ) {
                                        Icon(Icons.Rounded.Flip, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (state.flipHorizontal) "Flipped" else "Flip")
                                    }
                                }
                            }
                        }

                        EditorToolTab.TEXT_BORDER -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = state.overlayText,
                                    onValueChange = onOverlayTextChange,
                                    placeholder = { Text("Add quote or title (drag anywhere on preview)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("studio_text_overlay_input")
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf(0xFFF8FAFC, 0xFF38BDF8, 0xFFA78BFA, 0xFFFBBF24, 0xFF090B10).forEach { hex ->
                                        val selected = state.overlayTextColorHex == hex
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(hex))
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.4f),
                                                    shape = CircleShape
                                                )
                                                .clickable { onOverlayColorChange(hex) }
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    FilterChip(
                                        selected = state.overlayBackdropPill,
                                        onClick = onToggleOverlayBackdrop,
                                        label = { Text("Pill Bg") },
                                        modifier = Modifier.testTag("studio_text_pill_toggle")
                                    )
                                }
                                EditorSlider(
                                    "Size",
                                    state.overlayTextSizeSp,
                                    16f..42f,
                                    onOverlayTextSizeChange,
                                    "slider_text_size"
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(BorderFrameStyle.entries) { style ->
                                        FilterChip(
                                            selected = state.borderStyle == style,
                                            onClick = { onBorderStyleChange(style) },
                                            label = { Text(style.label) },
                                            modifier = Modifier.testTag("border_chip_${style.firestoreKey}")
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

    if (showTemplatePicker) {
        ModalBottomSheet(
            onDismissRequest = { showTemplatePicker = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Choose Studio Base Canvas", style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(editableTemplates, key = { it.id }) { item ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .width(92.dp)
                                .clickable {
                                    onSelectBaseWallpaper(item.id)
                                    showTemplatePicker = false
                                }
                        ) {
                            WallpaperArtView(
                                artSource = item.artSource,
                                isThumbnail = true,
                                contentDescription = item.title,
                                modifier = Modifier
                                    .size(width = 92.dp, height = 140.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (item.id == state.sourceWallpaperId) 2.dp else 1.dp,
                                        color = if (item.id == state.sourceWallpaperId) ElectricCyan else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var presetTitle by remember { mutableStateOf("My Studio Mix") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Save Studio Preset") },
            text = {
                OutlinedTextField(
                    value = presetTitle,
                    onValueChange = { presetTitle = it },
                    label = { Text("Preset Title") },
                    singleLine = true,
                    modifier = Modifier.testTag("preset_title_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSaveDialog = false
                        onSavePreset(presetTitle)
                    },
                    modifier = Modifier.testTag("confirm_save_preset_button")
                ) {
                    Text("Save to Cloud")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showApplySheet) {
        ApplyWallpaperBottomSheet(
            title = "Studio Creation",
            onApplyTarget = { target ->
                showApplySheet = false
                onApplyWallpaper(target)
            },
            onSaveCopy = {
                showApplySheet = false
                onExportGallery()
            },
            onDismiss = { showApplySheet = false }
        )
    }
}

@Composable
private fun EditorSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(56.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier
                .weight(1f)
                .testTag(tag)
        )
        Text(
            text = String.format("%.1f", value),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(36.dp)
        )
    }
}
