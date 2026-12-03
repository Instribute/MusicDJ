package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.InputControllerMode
import com.example.model.LoopPreset
import com.example.model.LoopPresetLibrary
import com.example.model.TrackState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioGridLine
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceBright
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CellEditorState
import com.example.viewmodel.CellEditorTab

@Composable
fun CellEditorOverlay(
    editor: CellEditorState,
    track: TrackState,
    isBarPreviewPlaying: Boolean,
    previewStep: Int,
    onClose: () -> Unit,
    onOpenTimbrePicker: () -> Unit,
    onSelectTab: (CellEditorTab) -> Unit,
    onSelectControllerMode: (InputControllerMode) -> Unit,
    onSelectStep: (Int) -> Unit,
    onSelectSustain: (Int) -> Unit,
    onToggleAutoAdvance: () -> Unit,
    onToggleShowAllLoops: () -> Unit,
    onApplyLoopPreset: (LoopPreset) -> Unit,
    onClearDraft: () -> Unit,
    onTriggerAndRecordNote: (Int) -> Unit,
    onToggleMatrixNote: (step: Int, midiNote: Int) -> Unit,
    onUpdateNoteDuration: (step: Int, midiNote: Int, newDuration: Int) -> Unit,
    onRemoveNote: (step: Int, midiNote: Int) -> Unit,
    onShiftOctave: (Int) -> Unit,
    onTogglePreview: () -> Unit,
    onSave: () -> Unit
) {
    BackHandler(onBack = onClose)
    val accentColor = Color(track.timbre.category.accentHex)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = StudioBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. Top Header Bar (Bar #, Track & Switchable Timbre Badge, Close)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeonCyan.copy(alpha = 0.16f))
                            .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ТАКТ ${editor.barIndex + 1}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = NeonCyan
                        )
                    }

                    // Tappable Timbre Chip so user can even swap timbre while editing!
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenTimbrePicker)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("editor_timbre_badge"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                        Text(
                            text = track.timbre.displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Сменить тембр",
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("editor_close_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Закрыть редактор", tint = TextSecondary)
                }
            }

            // 2. Hybrid Mode Tabs: Tab A "Готовые лупы" | Tab B "Ручной (16 шагов)"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorMainTabButton(
                    title = stringResource(R.string.editor_tab_loops),
                    selected = editor.activeTab == CellEditorTab.LOOPS,
                    accent = NeonCyan,
                    onClick = { onSelectTab(CellEditorTab.LOOPS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_tab_loops")
                )
                EditorMainTabButton(
                    title = stringResource(R.string.editor_tab_manual),
                    selected = editor.activeTab == CellEditorTab.MANUAL,
                    accent = accentColor,
                    onClick = { onSelectTab(CellEditorTab.MANUAL) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_tab_manual")
                )
            }

            HorizontalDivider(color = StudioBorder, thickness = 1.dp)

            // 3. Body Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                when (editor.activeTab) {
                    CellEditorTab.LOOPS -> {
                        ReadyLoopsTabContent(
                            editor = editor,
                            track = track,
                            accentColor = accentColor,
                            onToggleShowAll = onToggleShowAllLoops,
                            onSelectEmpty = onClearDraft,
                            onSelectLoop = onApplyLoopPreset
                        )
                    }

                    CellEditorTab.MANUAL -> {
                        ManualSequencerTabContent(
                            editor = editor,
                            accentColor = accentColor,
                            previewStep = previewStep,
                            onSelectControllerMode = onSelectControllerMode,
                            onSelectStep = onSelectStep,
                            onSelectSustain = onSelectSustain,
                            onToggleAutoAdvance = onToggleAutoAdvance,
                            onClearDraft = onClearDraft,
                            onTriggerAndRecordNote = onTriggerAndRecordNote,
                            onToggleMatrixNote = onToggleMatrixNote,
                            onUpdateNoteDuration = onUpdateNoteDuration,
                            onRemoveNote = onRemoveNote,
                            onShiftOctave = onShiftOctave
                        )
                    }
                }
            }

            HorizontalDivider(color = StudioBorder, thickness = 1.dp)

            // 4. Bottom Action Bar: Preview + Save to Timeline (safe navigationBarsPadding)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface)
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Preview 1-bar Loop Button
                val prevBg = if (isBarPreviewPlaying) StudioEmerald else StudioSurfaceBright
                val prevFg = if (isBarPreviewPlaying) StudioBg else StudioEmerald
                Row(
                    modifier = Modifier
                        .weight(0.95f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(prevBg)
                        .border(1.dp, StudioEmerald.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onTogglePreview)
                        .testTag("editor_preview_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isBarPreviewPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.editor_preview),
                        tint = prevFg,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isBarPreviewPlaying) "Стоп" else stringResource(R.string.editor_preview),
                        style = MaterialTheme.typography.labelLarge,
                        color = prevFg
                    )
                }

                // Save to Timeline Button
                Row(
                    modifier = Modifier
                        .weight(1.45f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NeonCyan)
                        .clickable(onClick = onSave)
                        .testTag("editor_save_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = StudioBg,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.editor_save),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = StudioBg
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorMainTabButton(
    title: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else StudioBg)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else StudioBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accent else TextSecondary
        )
    }
}

@Composable
private fun ReadyLoopsTabContent(
    editor: CellEditorState,
    track: TrackState,
    accentColor: Color,
    onToggleShowAll: () -> Unit,
    onSelectEmpty: () -> Unit,
    onSelectLoop: (LoopPreset) -> Unit
) {
    val loops = remember(track.timbre.category, editor.showAllLoops) {
        if (editor.showAllLoops) {
            LoopPresetLibrary.allLoops
        } else {
            LoopPresetLibrary.loopsForCategory(track.timbre.category)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Filter row: Recommended for timbre vs All loops
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Озвучка: ${track.timbre.shortName} (тап = предпрослушка)",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = TextSecondary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (editor.showAllLoops) NeonCyan.copy(alpha = 0.2f) else StudioSurfaceElevated)
                    .border(
                        1.dp,
                        if (editor.showAllLoops) NeonCyan else StudioBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(onClick = onToggleShowAll)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
                    .testTag("loops_show_all_toggle")
            ) {
                Text(
                    text = if (editor.showAllLoops) "Все (${LoopPresetLibrary.allLoops.size})" else "Показать все",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = if (editor.showAllLoops) NeonCyan else TextPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Empty / Pause Card
            item(key = "empty_pause") {
                val isEmptySelected = editor.draftPattern.isEmpty
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isEmptySelected) StudioCrimson.copy(alpha = 0.18f) else StudioSurfaceElevated
                        )
                        .border(
                            width = if (isEmptySelected) 1.5.dp else 1.dp,
                            color = if (isEmptySelected) StudioCrimson else StudioBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable(onClick = onSelectEmpty)
                        .padding(horizontal = 14.dp)
                        .testTag("loop_empty_pause"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = null,
                            tint = StudioCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.editor_empty_pause),
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Очистить ячейку (тишина в этом такте)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                color = TextSecondary
                            )
                        }
                    }
                    if (isEmptySelected) {
                        Icon(Icons.Filled.Check, contentDescription = "Выбрано", tint = StudioCrimson)
                    }
                }
            }

            // Ready-Made Loops
            items(loops, key = { it.id }) { preset ->
                val isSelected = editor.draftPattern.presetName == preset.name
                val itemAccent = if (editor.showAllLoops) Color(preset.recommendedCategory.accentHex) else accentColor
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) itemAccent.copy(alpha = 0.22f) else StudioSurfaceElevated
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) itemAccent else StudioBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectLoop(preset) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("loop_preset_${preset.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(itemAccent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                            contentDescription = "Прослушать луп",
                            tint = itemAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = preset.subtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Mini Pattern Bar Preview
                    Canvas(
                        modifier = Modifier
                            .width(66.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioBg)
                            .padding(3.dp)
                    ) {
                        val notes = preset.notes
                        if (notes.isEmpty()) return@Canvas
                        val minM = notes.minOf { it.midiNote }
                        val maxM = notes.maxOf { it.midiNote }
                        val span = (maxM - minM).coerceAtLeast(6).toFloat()
                        val sw = size.width / 16f
                        for (n in notes) {
                            val ny = 1f - ((n.midiNote - minM) / span).coerceIn(0f, 1f)
                            val bh = 3.5f
                            drawRoundRect(
                                color = itemAccent,
                                topLeft = Offset(n.clampedStep * sw, ny * (size.height - bh)),
                                size = Size((n.clampedDuration * sw - 1f).coerceAtLeast(2.5f), bh),
                                cornerRadius = CornerRadius(1.5f, 1.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualSequencerTabContent(
    editor: CellEditorState,
    accentColor: Color,
    previewStep: Int,
    onSelectControllerMode: (InputControllerMode) -> Unit,
    onSelectStep: (Int) -> Unit,
    onSelectSustain: (Int) -> Unit,
    onToggleAutoAdvance: () -> Unit,
    onClearDraft: () -> Unit,
    onTriggerAndRecordNote: (Int) -> Unit,
    onToggleMatrixNote: (step: Int, midiNote: Int) -> Unit,
    onUpdateNoteDuration: (step: Int, midiNote: Int, newDuration: Int) -> Unit,
    onRemoveNote: (step: Int, midiNote: Int) -> Unit,
    onShiftOctave: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP INDEPENDENT CONTROLLER SWITCHER (Piano | Guitar | Drum Pads)
        // Completely decoupled from the track's timbre!
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioSurface)
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ControllerSwitchPill(
                title = stringResource(R.string.editor_controller_piano),
                icon = Icons.Filled.Piano,
                selected = editor.controllerMode == InputControllerMode.PIANO,
                onClick = { onSelectControllerMode(InputControllerMode.PIANO) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("controller_switch_piano")
            )
            ControllerSwitchPill(
                title = stringResource(R.string.editor_controller_guitar),
                icon = Icons.Filled.MusicNote,
                selected = editor.controllerMode == InputControllerMode.GUITAR,
                onClick = { onSelectControllerMode(InputControllerMode.GUITAR) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("controller_switch_guitar")
            )
            ControllerSwitchPill(
                title = stringResource(R.string.editor_controller_drums),
                icon = Icons.Filled.GridView,
                selected = editor.controllerMode == InputControllerMode.DRUMS,
                onClick = { onSelectControllerMode(InputControllerMode.DRUMS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("controller_switch_drums")
            )
        }

        // Sustain Duration Selector + Auto-Step + Clear Bar Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = null,
                tint = StudioAmber,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.editor_sustain_label),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = TextSecondary
            )

            listOf(1, 2, 4, 8, 16).forEach { dur ->
                val isSel = editor.selectedDurationSteps == dur
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) StudioAmber else StudioSurfaceElevated)
                        .border(
                            1.dp,
                            if (isSel) StudioAmber else StudioBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectSustain(dur) }
                        .padding(horizontal = 9.dp)
                        .testTag("sustain_option_$dur"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${dur}ш",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isSel) StudioBg else TextPrimary
                    )
                }
            }

            Spacer(Modifier.width(4.dp))

            // Auto-Step toggle
            Box(
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (editor.autoAdvanceStep) NeonCyan.copy(alpha = 0.22f) else StudioSurfaceElevated)
                    .border(
                        1.dp,
                        if (editor.autoAdvanceStep) NeonCyan else StudioBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(onClick = onToggleAutoAdvance)
                    .padding(horizontal = 8.dp)
                    .testTag("editor_auto_step_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.editor_auto_step),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = if (editor.autoAdvanceStep) NeonCyan else TextSecondary
                )
            }

            // Clear bar button
            Box(
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StudioCrimson.copy(alpha = 0.14f))
                    .border(1.dp, StudioCrimson.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onClearDraft)
                    .padding(horizontal = 8.dp)
                    .testTag("editor_clear_draft_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.editor_clear_bar),
                    tint = StudioCrimson,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Active Input Controller Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (editor.controllerMode) {
                InputControllerMode.PIANO -> {
                    PianoControllerView(
                        pattern = editor.draftPattern,
                        selectedStep = editor.selectedStep,
                        previewStep = previewStep,
                        pianoOctave = editor.pianoOctave,
                        accentColor = accentColor,
                        onSelectStep = onSelectStep,
                        onToggleRollCell = onToggleMatrixNote,
                        onPressPianoKey = onTriggerAndRecordNote,
                        onUpdateNoteDuration = onUpdateNoteDuration,
                        onRemoveNote = onRemoveNote,
                        onShiftOctave = onShiftOctave
                    )
                }

                InputControllerMode.GUITAR -> {
                    GuitarFretboardControllerView(
                        pattern = editor.draftPattern,
                        selectedStep = editor.selectedStep,
                        previewStep = previewStep,
                        accentColor = accentColor,
                        onSelectStep = onSelectStep,
                        onFretTap = onTriggerAndRecordNote,
                        onUpdateNoteDuration = onUpdateNoteDuration,
                        onRemoveNote = onRemoveNote
                    )
                }

                InputControllerMode.DRUMS -> {
                    DrumPadsControllerView(
                        pattern = editor.draftPattern,
                        selectedStep = editor.selectedStep,
                        previewStep = previewStep,
                        onSelectStep = onSelectStep,
                        onToggleMatrixCell = onToggleMatrixNote,
                        onPadTap = onTriggerAndRecordNote
                    )
                }
            }
        }
    }
}

@Composable
private fun ControllerSwitchPill(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) NeonCyan else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) StudioBg else TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
            color = if (selected) StudioBg else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
