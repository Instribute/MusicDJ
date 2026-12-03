package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BarPattern
import com.example.model.TrackState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioGridLine
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceBright
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val TRACK_HEADER_WIDTH = 138.dp
private val BAR_CELL_WIDTH = 78.dp
private val TRACK_ROW_HEIGHT = 104.dp

@Composable
fun TimelineGrid(
    tracks: List<TrackState>,
    totalBars: Int,
    playheadBarPosition: Float,
    hasCopiedPattern: Boolean,
    onSeekBar: (Int) -> Unit,
    onOpenTimbrePicker: (Int) -> Unit,
    onToggleMute: (Int) -> Unit,
    onToggleSolo: (Int) -> Unit,
    onVolumeChange: (Int, Float) -> Unit,
    onOpenCellEditor: (trackId: Int, barIndex: Int) -> Unit,
    onCopyCell: (trackId: Int, barIndex: Int) -> Unit,
    onPasteCell: (trackId: Int, barIndex: Int) -> Unit,
    onClearCell: (trackId: Int, barIndex: Int) -> Unit,
    onAddBars: () -> Unit,
    onAddTrack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalScrollState = rememberScrollState()
    val verticalScrollState = rememberScrollState()
    val density = LocalDensity.current
    val anySolo = tracks.any { it.isSolo }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg)
    ) {
        // 1. Sticky Bar Ruler Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .background(StudioSurface)
        ) {
            // Left Corner Label
            Box(
                modifier = Modifier
                    .width(TRACK_HEADER_WIDTH)
                    .fillMaxHeight()
                    .background(StudioSurface)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "ДОРОЖКИ ${tracks.size}/8",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }

            // Horizontally scrolling bar numbers + playhead indicator triangle
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .horizontalScroll(horizontalScrollState),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (barIdx in 0 until totalBars) {
                        val isGroupStart = barIdx % 4 == 0
                        Box(
                            modifier = Modifier
                                .width(BAR_CELL_WIDTH)
                                .fillMaxHeight()
                                .background(if (isGroupStart) StudioSurfaceElevated else StudioSurface)
                                .clickable { onSeekBar(barIdx) }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "T${barIdx + 1}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = if (isGroupStart) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp,
                                color = if (isGroupStart) NeonCyan else TextSecondary
                            )
                        }
                    }

                    // +4 Bars button right at the end of the ruler
                    Box(
                        modifier = Modifier
                            .width(72.dp)
                            .fillMaxHeight()
                            .background(NeonCyan.copy(alpha = 0.14f))
                            .clickable(onClick = onAddBars)
                            .testTag("add_bars_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+4",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = NeonCyan
                        )
                    }
                }

                // Playhead Triangle on Ruler
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellPx = with(density) { BAR_CELL_WIDTH.toPx() }
                    val x = playheadBarPosition * cellPx - horizontalScrollState.value.toFloat()
                    if (x in -10f..(size.width + 10f)) {
                        val tri = Path().apply {
                            moveTo(x - 7f, 0f)
                            lineTo(x + 7f, 0f)
                            lineTo(x, 12f)
                            close()
                        }
                        drawPath(tri, color = NeonCyan)
                        drawLine(
                            color = NeonCyan,
                            start = Offset(x, 10f),
                            end = Offset(x, size.height),
                            strokeWidth = 2.5f
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = StudioBorder, thickness = 1.dp)

        // 2. Vertically Scrollable Tracks Body with synchronized horizontal grid & smooth playhead beam
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(verticalScrollState)
                    .navigationBarsPadding()
            ) {
                tracks.forEach { track ->
                    val isEffectivelyMuted = track.isMuted || (anySolo && !track.isSolo)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(TRACK_ROW_HEIGHT)
                            .background(StudioBg)
                    ) {
                        // Fixed Left Track Control Panel
                        TrackHeaderPanel(
                            track = track,
                            isEffectivelyMuted = isEffectivelyMuted,
                            onOpenTimbrePicker = { onOpenTimbrePicker(track.id) },
                            onToggleMute = { onToggleMute(track.id) },
                            onToggleSolo = { onToggleSolo(track.id) },
                            onVolumeChange = { onVolumeChange(track.id, it) }
                        )

                        // Horizontally Scrollable Bar Cells for this Track
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .horizontalScroll(horizontalScrollState)
                                .alpha(if (isEffectivelyMuted) 0.42f else 1f)
                        ) {
                            for (barIdx in 0 until totalBars) {
                                val pattern = track.getBar(barIdx)
                                val accentColor = Color(track.timbre.category.accentHex)
                                BarCellItem(
                                    trackId = track.id,
                                    barIndex = barIdx,
                                    pattern = pattern,
                                    accentColor = accentColor,
                                    hasCopiedPattern = hasCopiedPattern,
                                    onTap = { onOpenCellEditor(track.id, barIdx) },
                                    onCopy = { onCopyCell(track.id, barIdx) },
                                    onPaste = { onPasteCell(track.id, barIdx) },
                                    onClear = { onClearCell(track.id, barIdx) }
                                )
                            }

                            // Trailing spacer aligned with "+4" button in ruler
                            Box(
                                modifier = Modifier
                                    .width(72.dp)
                                    .fillMaxHeight()
                                    .background(StudioBg)
                                    .clickable(onClick = onAddBars),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.timeline_add_bars),
                                    tint = TextMuted.copy(alpha = 0.55f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = StudioGridLine, thickness = 1.dp)
                }

                // Add Track Button (up to 8 tracks)
                if (tracks.size < 8) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(StudioSurfaceElevated)
                            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                            .clickable(onClick = onAddTrack)
                            .testTag("add_track_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${stringResource(R.string.timeline_add_track)} (${tracks.size}/8)",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan
                        )
                    }
                }

                // Helper footer hint when all bars are empty
                val isSongEmpty = tracks.all { it.bars.isEmpty() }
                if (isSongEmpty) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioSurface.copy(alpha = 0.7f))
                            .border(1.dp, StudioGridLine, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Нажмите на любую ячейку сетки, чтобы выбрать готовый луп или записать ноты вручную на пианино, гитаре или драм-пэдах.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }

            // Smooth vertical Playhead Beam overlaid cleanly across the bar grid area
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = TRACK_HEADER_WIDTH)
            ) {
                val cellPx = with(density) { BAR_CELL_WIDTH.toPx() }
                val x = playheadBarPosition * cellPx - horizontalScrollState.value.toFloat()
                if (x in 0f..size.width) {
                    // Subtle glow halo
                    drawLine(
                        color = NeonCyan.copy(alpha = 0.22f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 9f
                    )
                    // Sharp playhead cursor line
                    drawLine(
                        color = NeonCyan,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 2.5f
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackHeaderPanel(
    track: TrackState,
    isEffectivelyMuted: Boolean,
    onOpenTimbrePicker: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSolo: () -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val accent = Color(track.timbre.category.accentHex)

    Row(
        modifier = Modifier
            .width(TRACK_HEADER_WIDTH)
            .fillMaxHeight()
            .background(StudioSurface)
            .border(width = 0.5.dp, color = StudioBorder)
    ) {
        // Color accent stripe
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(if (isEffectivelyMuted) accent.copy(alpha = 0.35f) else accent)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Timbre selector chip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenTimbrePicker)
                    .padding(horizontal = 6.dp)
                    .testTag("track_timbre_${track.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = track.timbre.shortName,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 11.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.track_select_timbre),
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Large [M] and [S] buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val muteBg = if (track.isMuted) StudioCrimson else StudioSurfaceBright
                val muteFg = if (track.isMuted) TextPrimary else TextSecondary
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(muteBg)
                        .border(
                            1.dp,
                            if (track.isMuted) StudioCrimson else StudioBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(onClick = onToggleMute)
                        .testTag("track_mute_${track.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "M",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = muteFg
                    )
                }

                val soloBg = if (track.isSolo) StudioAmber else StudioSurfaceBright
                val soloFg = if (track.isSolo) StudioBg else TextSecondary
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(soloBg)
                        .border(
                            1.dp,
                            if (track.isSolo) StudioAmber else StudioBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(onClick = onToggleSolo)
                        .testTag("track_solo_${track.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = soloFg
                    )
                }
            }

            // Compact Volume Slider
            Slider(
                value = track.volume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = StudioSurfaceBright
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .testTag("track_volume_${track.id}")
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BarCellItem(
    trackId: Int,
    barIndex: Int,
    pattern: BarPattern,
    accentColor: Color,
    hasCopiedPattern: Boolean,
    onTap: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit
) {
    var showContextMenu by remember { mutableStateOf(false) }
    val isPhraseAccent = (barIndex / 4) % 2 == 0
    val emptyBg = if (isPhraseAccent) StudioSurface.copy(alpha = 0.65f) else StudioBg

    Box(
        modifier = Modifier
            .width(BAR_CELL_WIDTH)
            .fillMaxHeight()
            .padding(horizontal = 2.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (pattern.isEmpty) {
                    Brush.verticalGradient(listOf(emptyBg, emptyBg))
                } else {
                    Brush.verticalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.34f),
                            accentColor.copy(alpha = 0.16f)
                        )
                    )
                }
            )
            .border(
                width = if (pattern.isEmpty) 1.dp else 1.5.dp,
                color = if (pattern.isEmpty) StudioGridLine else accentColor.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp)
            )
            .combinedClickable(
                onClick = onTap,
                onLongClick = { showContextMenu = true }
            )
            .testTag("cell_${trackId}_${barIndex}")
    ) {
        if (pattern.isEmpty) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(StudioBorder)
                    .align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = pattern.presetName ?: "${pattern.notes.size} нот",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Mini Piano-Roll / Note Density Preview
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 4.dp)
                ) {
                    val notes = pattern.notes
                    if (notes.isEmpty()) return@Canvas
                    val minMidi = notes.minOf { it.midiNote }
                    val maxMidi = notes.maxOf { it.midiNote }
                    val span = (maxMidi - minMidi).coerceAtLeast(6).toFloat()
                    val stepW = size.width / 16f

                    for (n in notes) {
                        val normY = 1f - ((n.midiNote - minMidi) / span).coerceIn(0f, 1f)
                        val barH = (size.height / 7f).coerceIn(3f, 7f)
                        val y = normY * (size.height - barH)
                        val x = n.clampedStep * stepW
                        val w = (n.clampedDuration * stepW - 1f).coerceAtLeast(3f)
                        drawRoundRect(
                            color = accentColor,
                            topLeft = Offset(x, y),
                            size = Size(w, barH),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
        }

        DropdownMenu(
            expanded = showContextMenu,
            onDismissRequest = { showContextMenu = false },
            containerColor = StudioSurfaceElevated
        ) {
            DropdownMenuItem(
                text = { Text("Редактировать", color = TextPrimary) },
                leadingIcon = { Icon(Icons.Filled.Edit, null, tint = NeonCyan) },
                onClick = {
                    showContextMenu = false
                    onTap()
                }
            )
            if (!pattern.isEmpty) {
                DropdownMenuItem(
                    text = { Text("Копировать", color = TextPrimary) },
                    leadingIcon = { Icon(Icons.Filled.ContentCopy, null, tint = TextSecondary) },
                    onClick = {
                        showContextMenu = false
                        onCopy()
                    }
                )
            }
            if (hasCopiedPattern) {
                DropdownMenuItem(
                    text = { Text("Вставить", color = NeonCyan) },
                    leadingIcon = { Icon(Icons.Filled.ContentPaste, null, tint = NeonCyan) },
                    onClick = {
                        showContextMenu = false
                        onPaste()
                    }
                )
            }
            if (!pattern.isEmpty) {
                DropdownMenuItem(
                    text = { Text("Очистить ячейку", color = StudioCrimson) },
                    leadingIcon = { Icon(Icons.Filled.DeleteOutline, null, tint = StudioCrimson) },
                    onClick = {
                        showContextMenu = false
                        onClear()
                    }
                )
            }
        }
    }
}
