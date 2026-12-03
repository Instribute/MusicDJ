package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BarPattern
import com.example.model.DrumPad
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioGridLine
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * 7-voice Drum Step Matrix (Kick, Snare, Hi-Hat Closed, Hi-Hat Open, Clap, Tom, Crash)
 * + 7 large tactile MPC-style live drum pads at the bottom.
 */
@Composable
fun DrumPadsControllerView(
    pattern: BarPattern,
    selectedStep: Int,
    previewStep: Int,
    onSelectStep: (Int) -> Unit,
    onToggleMatrixCell: (step: Int, midiNote: Int) -> Unit,
    onPadTap: (midiNote: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hScroll = rememberScrollState()
    val stepWidth = 34.dp
    val rowHeight = 32.dp

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. 7-Row × 16-Step Drum Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioBg)
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .verticalScroll(rememberScrollState())
        ) {
            // Step header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(StudioSurface)
            ) {
                Box(
                    modifier = Modifier
                        .width(78.dp)
                        .fillMaxHeight()
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "ПЭД",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = TextSecondary
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .horizontalScroll(hScroll)
                ) {
                    for (step in 0 until 16) {
                        val isLive = step == previewStep
                        val isSel = step == selectedStep
                        Box(
                            modifier = Modifier
                                .width(stepWidth)
                                .fillMaxHeight()
                                .background(
                                    when {
                                        isLive -> StudioEmerald.copy(alpha = 0.28f)
                                        isSel -> NeonCyan.copy(alpha = 0.22f)
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { onSelectStep(step) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${step + 1}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = if (step % 4 == 0 || isSel) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 10.sp,
                                color = when {
                                    isLive -> StudioEmerald
                                    isSel -> NeonCyan
                                    step % 4 == 0 -> TextPrimary
                                    else -> TextSecondary
                                }
                            )
                        }
                    }
                }
            }

            // 7 Drum Rows
            DrumPad.entries.forEach { pad ->
                val padColor = Color(pad.accentHex)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .border(0.5.dp, StudioGridLine)
                ) {
                    Row(
                        modifier = Modifier
                            .width(78.dp)
                            .fillMaxHeight()
                            .background(StudioSurface)
                            .clickable { onPadTap(pad.midiNote) }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(padColor)
                        )
                        Text(
                            text = pad.label,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 9.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .horizontalScroll(hScroll)
                    ) {
                        for (step in 0 until 16) {
                            val isActive = pattern.notes.any {
                                it.clampedStep == step && it.midiNote == pad.midiNote
                            }
                            val isBeat = step % 4 == 0
                            val isLive = step == previewStep
                            val isSel = step == selectedStep
                            Box(
                                modifier = Modifier
                                    .width(stepWidth)
                                    .fillMaxHeight()
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when {
                                            isActive && isLive -> Color.White
                                            isActive -> padColor
                                            isLive -> StudioEmerald.copy(alpha = 0.22f)
                                            isSel -> NeonCyan.copy(alpha = 0.14f)
                                            isBeat -> StudioSurfaceElevated
                                            else -> StudioSurface
                                        }
                                    )
                                    .border(
                                        width = if (isSel) 1.dp else 0.5.dp,
                                        color = if (isSel) NeonCyan else StudioGridLine,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onToggleMatrixCell(step, pad.midiNote) }
                                    .testTag("drum_cell_${pad.name}_$step")
                            )
                        }
                    }
                }
            }
        }

        // 2. Large Tactile Live MPC-Style Drum Pads (writes directly to selectedStep + live sound!)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "ДРАМ-ПЭДЫ • Запись в шаг ${selectedStep + 1}",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = TextSecondary
            )

            val topRowPads = listOf(DrumPad.KICK, DrumPad.SNARE, DrumPad.HIHAT_CLOSED, DrumPad.HIHAT_OPEN)
            val bottomRowPads = listOf(DrumPad.CLAP, DrumPad.TOM, DrumPad.CRASH)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                topRowPads.forEach { pad ->
                    val activeOnStep = pattern.notes.any {
                        it.clampedStep == selectedStep && it.midiNote == pad.midiNote
                    }
                    LiveDrumPadButton(
                        pad = pad,
                        isActiveOnStep = activeOnStep,
                        onClick = { onPadTap(pad.midiNote) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                bottomRowPads.forEach { pad ->
                    val activeOnStep = pattern.notes.any {
                        it.clampedStep == selectedStep && it.midiNote == pad.midiNote
                    }
                    LiveDrumPadButton(
                        pad = pad,
                        isActiveOnStep = activeOnStep,
                        onClick = { onPadTap(pad.midiNote) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveDrumPadButton(
    pad: DrumPad,
    isActiveOnStep: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = Color(pad.accentHex)
    Column(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActiveOnStep) color.copy(alpha = 0.34f) else StudioSurfaceElevated)
            .border(
                width = if (isActiveOnStep) 2.dp else 1.dp,
                color = if (isActiveOnStep) color else color.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp)
            .testTag("live_pad_${pad.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = pad.shortLabel,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (isActiveOnStep) Color.White else color
        )
        Text(
            text = pad.label,
            fontSize = 9.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
