package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BarPattern
import com.example.model.MidiUtils
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Interactive 6-string Guitar Fretboard Controller (Standard E A D G B E tuning, Open 0 + 12 frets).
 * Completely independent of the track's timbre — lets the user play chords or riffs on ANY instrument!
 */
@Composable
fun GuitarFretboardControllerView(
    pattern: BarPattern,
    selectedStep: Int,
    previewStep: Int,
    accentColor: Color,
    onSelectStep: (Int) -> Unit,
    onFretTap: (midiNote: Int) -> Unit,
    onUpdateNoteDuration: (step: Int, midiNote: Int, newDuration: Int) -> Unit,
    onRemoveNote: (step: Int, midiNote: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val notesAtSelectedStep = remember(pattern, selectedStep) {
        pattern.notes.filter { it.clampedStep == selectedStep }.sortedByDescending { it.midiNote }
    }
    val activeMidisOnStep = remember(notesAtSelectedStep) {
        notesAtSelectedStep.map { it.midiNote }.toSet()
    }
    val fretboardScroll = rememberScrollState()
    val fretWidth = 54.dp
    val inlayFrets = remember { setOf(3, 5, 7, 9, 12) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. 16-Step Selector Strip
        StepSelectorStrip(
            selectedStep = selectedStep,
            previewStep = previewStep,
            pattern = pattern,
            accentColor = accentColor,
            onSelectStep = onSelectStep
        )

        // 2. Active Step Notes & Sustain Stretch Bar
        SelectedStepNotesBar(
            selectedStep = selectedStep,
            notes = notesAtSelectedStep,
            accentColor = accentColor,
            onUpdateDuration = onUpdateNoteDuration,
            onRemoveNote = onRemoveNote
        )

        // 3. Fretboard Info Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ГИТАРНЫЙ ГРИФ • Строй E A D G B E (12 ладов)",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = TextSecondary
            )
            Text(
                text = "Свайп ⇄ лады",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = NeonCyan
            )
        }

        // 4. Interactive 6-String × (Open + 12 Frets) Fretboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1F1612), Color(0xFF17110E), Color(0xFF1F1612))
                    )
                )
                .border(1.5.dp, StudioBorder, RoundedCornerShape(14.dp))
                .padding(vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(fretboardScroll)
            ) {
                // Fret columns 0 (Open String / Nut) .. 12
                for (fret in 0..12) {
                    val isNut = fret == 0
                    val isInlay = fret in inlayFrets
                    Column(
                        modifier = Modifier
                            .width(if (isNut) 56.dp else fretWidth)
                            .fillMaxHeight()
                            .background(if (isNut) StudioSurfaceElevated else Color.Transparent)
                    ) {
                        // Fret Number Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .background(if (isNut) StudioSurface else Color.Black.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isNut) "0" else "$fret",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = if (isInlay || isNut) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 10.sp,
                                color = if (isInlay) StudioAmber else if (isNut) NeonCyan else TextMuted
                            )
                        }

                        // 6 Strings from High E1 (top) to Low E6 (bottom)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            // Fret wire on right edge (thick bone nut for fret 0, silver wire for 1..12)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(if (isNut) 4.dp else 2.dp)
                                    .fillMaxHeight()
                                    .background(
                                        if (isNut) Color(0xFFE2D5C0) else Color(0xFF64748B).copy(alpha = 0.65f)
                                    )
                            )

                            // Fret pearl inlay dot(s) in background
                            if (fret == 12) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    verticalArrangement = Arrangement.spacedBy(52.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD6C7A9).copy(alpha = 0.35f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD6C7A9).copy(alpha = 0.35f))
                                    )
                                }
                            } else if (isInlay) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFD6C7A9).copy(alpha = 0.35f))
                                        .align(Alignment.Center)
                                )
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                MidiUtils.STANDARD_GUITAR_STRINGS.forEach { stringSpec ->
                                    val midiNote = stringSpec.openMidi + fret
                                    val isActive = midiNote in activeMidisOnStep
                                    val stringThickness = (1.2f + (stringSpec.stringNumber - 1) * 0.45f).dp

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .clickable { onFretTap(midiNote) }
                                            .testTag("guitar_s${stringSpec.stringNumber}_f${fret}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Metallic Guitar String Line
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(stringThickness)
                                                .background(
                                                    if (isActive) {
                                                        accentColor
                                                    } else if (stringSpec.stringNumber >= 4) {
                                                        Color(0xFFC8A97E).copy(alpha = 0.72f) // wound bronze bass strings
                                                    } else {
                                                        Color(0xFFCBD5E1).copy(alpha = 0.72f) // steel treble strings
                                                    }
                                                )
                                        )

                                        // Finger Marker / Open String Label
                                        if (isActive) {
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 38.dp, height = 26.dp)
                                                    .clip(RoundedCornerShape(13.dp))
                                                    .background(accentColor)
                                                    .border(1.5.dp, Color.White, RoundedCornerShape(13.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = MidiUtils.midiToName(midiNote),
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    color = StudioBg
                                                )
                                            }
                                        } else if (isNut) {
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 34.dp, height = 22.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(StudioBg.copy(alpha = 0.85f))
                                                    .border(1.dp, StudioBorder, RoundedCornerShape(6.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = stringSpec.label,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    color = TextPrimary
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
    }
}
