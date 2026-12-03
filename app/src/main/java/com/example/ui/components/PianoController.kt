package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BarPattern
import com.example.model.MidiUtils
import com.example.model.NoteEvent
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

@Composable
fun PianoControllerView(
    pattern: BarPattern,
    selectedStep: Int,
    previewStep: Int,
    pianoOctave: Int,
    accentColor: Color,
    onSelectStep: (Int) -> Unit,
    onToggleRollCell: (step: Int, midiNote: Int) -> Unit,
    onPressPianoKey: (midiNote: Int) -> Unit,
    onUpdateNoteDuration: (step: Int, midiNote: Int, newDuration: Int) -> Unit,
    onRemoveNote: (step: Int, midiNote: Int) -> Unit,
    onShiftOctave: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val stepCellWidth = 34.dp
    val pitchRowHeight = 22.dp
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()

    // Display 1.5 octaves (18 semitones) centered around pianoOctave in the Piano Roll
    val lowMidi = ((pianoOctave + 1) * 12).coerceIn(36, 72)
    val highMidi = (lowMidi + 17).coerceAtMost(96)
    val pitchRows = remember(lowMidi, highMidi) { (highMidi downTo lowMidi).toList() }

    val notesAtSelectedStep = remember(pattern, selectedStep) {
        pattern.notes.filter { it.clampedStep == selectedStep }.sortedByDescending { it.midiNote }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 1. Step Selector Strip (1..16)
        StepSelectorStrip(
            selectedStep = selectedStep,
            previewStep = previewStep,
            pattern = pattern,
            accentColor = accentColor,
            onSelectStep = onSelectStep
        )

        // 2. Piano Roll Grid (scrollable vertically & horizontally, shows sustained note bars!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioBg)
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(vScroll)
            ) {
                // Pitch Labels Column
                Column(modifier = Modifier.width(38.dp)) {
                    pitchRows.forEach { midi ->
                        val isBlack = MidiUtils.isBlackKey(midi)
                        val isC = midi % 12 == 0
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(pitchRowHeight)
                                .background(if (isBlack) StudioBg else StudioSurface)
                                .border(0.5.dp, StudioGridLine)
                                .clickable { onPressPianoKey(midi) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = MidiUtils.midiToName(midi),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = if (isC) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 9.sp,
                                color = if (isC) NeonCyan else TextSecondary
                            )
                        }
                    }
                }

                // 16-step Roll Matrix + Sustained Note Bars Overlay
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(hScroll)
                ) {
                    Column {
                        pitchRows.forEach { midi ->
                            val isBlack = MidiUtils.isBlackKey(midi)
                            Row {
                                for (step in 0 until 16) {
                                    val isBeat = step % 4 == 0
                                    val isSelectedCol = step == selectedStep
                                    val isLiveCol = step == previewStep
                                    val bg = when {
                                        isLiveCol -> StudioEmerald.copy(alpha = 0.18f)
                                        isSelectedCol -> NeonCyan.copy(alpha = 0.12f)
                                        isBlack -> StudioBg
                                        isBeat -> StudioSurfaceElevated.copy(alpha = 0.55f)
                                        else -> StudioSurface.copy(alpha = 0.4f)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(stepCellWidth)
                                            .height(pitchRowHeight)
                                            .background(bg)
                                            .border(0.5.dp, StudioGridLine)
                                            .clickable { onToggleRollCell(step, midi) }
                                    )
                                }
                            }
                        }
                    }

                    // Draw actual sustained note bars across durationSteps
                    pattern.notes.forEach { note ->
                        val rowIdx = pitchRows.indexOf(note.midiNote)
                        if (rowIdx >= 0) {
                            val isSelected = note.clampedStep == selectedStep
                            Box(
                                modifier = Modifier
                                    .offset(
                                        x = stepCellWidth * note.clampedStep + 1.dp,
                                        y = pitchRowHeight * rowIdx + 2.dp
                                    )
                                    .width(stepCellWidth * note.clampedDuration - 2.dp)
                                    .height(pitchRowHeight - 4.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (isSelected) StudioAmber else accentColor)
                                    .border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(5.dp)
                                    )
                                    .clickable {
                                        onSelectStep(note.clampedStep)
                                        onToggleRollCell(note.clampedStep, note.midiNote)
                                    },
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = if (note.clampedDuration > 1) {
                                        "${MidiUtils.midiToName(note.midiNote)}→${note.clampedDuration}"
                                    } else {
                                        MidiUtils.midiToName(note.midiNote)
                                    },
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.sp,
                                    color = StudioBg,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Active Step Notes & Sustain Stretch Strip (stretch/shorten any note with 1 tap!)
        SelectedStepNotesBar(
            selectedStep = selectedStep,
            notes = notesAtSelectedStep,
            accentColor = accentColor,
            onUpdateDuration = onUpdateNoteDuration,
            onRemoveNote = onRemoveNote
        )

        // 4. Interactive Piano Keyboard (with Octave -/+ Controls)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(StudioSurface)
                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "КЛАВИАТУРА • Октава C$pianoOctave–E${pianoOctave + 1}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StudioSurfaceBright)
                            .clickable { onShiftOctave(-1) }
                            .testTag("piano_octave_down"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Октава ниже", tint = TextPrimary)
                    }
                    Text(
                        text = "OCT $pianoOctave",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = NeonCyan
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StudioSurfaceBright)
                            .clickable { onShiftOctave(1) }
                            .testTag("piano_octave_up"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Октава выше", tint = TextPrimary)
                    }
                }
            }

            InteractivePianoKeyboard(
                baseMidiC = (pianoOctave + 1) * 12,
                activeMidisOnStep = notesAtSelectedStep.map { it.midiNote }.toSet(),
                accentColor = accentColor,
                onKeyTap = onPressPianoKey
            )
        }
    }
}

@Composable
private fun InteractivePianoKeyboard(
    baseMidiC: Int,
    activeMidisOnStep: Set<Int>,
    accentColor: Color,
    onKeyTap: (Int) -> Unit
) {
    // 10 white keys: C, D, E, F, G, A, B, C+1, D+1, E+1
    val whiteOffsets = listOf(0, 2, 4, 5, 7, 9, 11, 12, 14, 16)
    // Black keys positioned between white keys: (leftWhiteIndex, semitoneOffset)
    val blackKeySpecs = listOf(
        0 to 1,  // C#
        1 to 3,  // D#
        3 to 6,  // F#
        4 to 8,  // G#
        5 to 10, // A#
        7 to 13, // C#+1
        8 to 15  // D#+1
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(118.dp)
    ) {
        val whiteKeyWidth = maxWidth / whiteOffsets.size
        val blackKeyWidth = whiteKeyWidth * 0.66f

        // White Keys Layer
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            whiteOffsets.forEach { offset ->
                val midi = baseMidiC + offset
                val isActive = midi in activeMidisOnStep
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp, topStart = 3.dp, topEnd = 3.dp))
                        .background(if (isActive) accentColor else Color(0xFFE9EEF5))
                        .border(
                            width = 1.dp,
                            color = if (isActive) Color.White else Color(0xFF94A3B8),
                            shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp, topStart = 3.dp, topEnd = 3.dp)
                        )
                        .clickable { onKeyTap(midi) }
                        .padding(bottom = 6.dp)
                        .testTag("piano_key_$midi"),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        text = MidiUtils.midiToName(midi),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = if (isActive) StudioBg else Color(0xFF334155)
                    )
                }
            }
        }

        // Black Keys Layer
        blackKeySpecs.forEach { (whiteIdx, offset) ->
            val midi = baseMidiC + offset
            val isActive = midi in activeMidisOnStep
            val xOffset = whiteKeyWidth * (whiteIdx + 1) - (blackKeyWidth / 2f)
            Box(
                modifier = Modifier
                    .offset(x = xOffset)
                    .width(blackKeyWidth)
                    .height(70.dp)
                    .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                    .background(if (isActive) StudioAmber else Color(0xFF141A23))
                    .border(
                        width = 1.dp,
                        color = if (isActive) Color.White else StudioBorder,
                        shape = RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)
                    )
                    .clickable { onKeyTap(midi) }
                    .padding(bottom = 5.dp)
                    .testTag("piano_key_$midi"),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = "#",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = if (isActive) StudioBg else TextMuted
                )
            }
        }
    }
}

@Composable
fun StepSelectorStrip(
    selectedStep: Int,
    previewStep: Int,
    pattern: BarPattern,
    accentColor: Color,
    onSelectStep: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (step in 0 until 16) {
            val isSelected = step == selectedStep
            val isLive = step == previewStep
            val count = pattern.notes.count { it.clampedStep == step }
            val isBeat = step % 4 == 0
            Column(
                modifier = Modifier
                    .size(width = 36.dp, height = 38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        when {
                            isLive -> StudioEmerald.copy(alpha = 0.28f)
                            isSelected -> NeonCyan.copy(alpha = 0.24f)
                            count > 0 -> accentColor.copy(alpha = 0.18f)
                            isBeat -> StudioSurfaceElevated
                            else -> StudioSurface
                        }
                    )
                    .border(
                        width = if (isSelected || isLive) 1.5.dp else 1.dp,
                        color = when {
                            isLive -> StudioEmerald
                            isSelected -> NeonCyan
                            count > 0 -> accentColor.copy(alpha = 0.7f)
                            else -> StudioBorder
                        },
                        shape = RoundedCornerShape(9.dp)
                    )
                    .clickable { onSelectStep(step) }
                    .testTag("editor_step_$step"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${step + 1}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = when {
                        isLive -> StudioEmerald
                        isSelected -> NeonCyan
                        else -> TextPrimary
                    }
                )
                if (count > 0) {
                    Text(
                        text = "•".repeat(count.coerceAtMost(3)),
                        fontSize = 8.sp,
                        color = accentColor,
                        lineHeight = 8.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SelectedStepNotesBar(
    selectedStep: Int,
    notes: List<NoteEvent>,
    accentColor: Color,
    onUpdateDuration: (step: Int, midiNote: Int, newDuration: Int) -> Unit,
    onRemoveNote: (step: Int, midiNote: Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(StudioSurface)
            .border(1.dp, StudioGridLine, RoundedCornerShape(10.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Шаг ${selectedStep + 1}:",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = NeonCyan
        )
        if (notes.isEmpty()) {
            Text(
                text = "Пауза — нажмите клавишу или лад для записи",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = TextMuted
            )
        } else {
            notes.forEach { note ->
                Row(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.2f))
                        .border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = MidiUtils.midiToName(note.midiNote),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                    // Sustain - / + buttons to stretch note right on step!
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Короче",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                onUpdateDuration(note.clampedStep, note.midiNote, note.clampedDuration - 1)
                            }
                    )
                    Text(
                        text = "${note.clampedDuration}ш",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = StudioAmber
                    )
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Тянуть дольше",
                        tint = StudioAmber,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                onUpdateDuration(note.clampedStep, note.midiNote, note.clampedDuration + 1)
                            }
                    )
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Удалить ноту",
                        tint = StudioCrimson,
                        modifier = Modifier
                            .size(15.dp)
                            .clickable { onRemoveNote(note.clampedStep, note.midiNote) }
                    )
                }
            }
        }
    }
}
