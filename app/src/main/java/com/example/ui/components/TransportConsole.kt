package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceBright
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TransportConsole(
    bpm: Int,
    isPlaying: Boolean,
    isLooping: Boolean,
    playheadBarPosition: Float,
    totalBars: Int,
    onPlayPause: () -> Unit,
    onStop: () -> Unit,
    onToggleLoop: () -> Unit,
    onAdjustBpm: (Int) -> Unit,
    onExportWav: () -> Unit,
    onLoadDemo: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StudioSurfaceElevated, StudioSurface)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Brand + BPM Control + WAV Export + Overflow
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand LED Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) StudioEmerald else NeonCyan)
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    ),
                    color = TextPrimary
                )
            }

            // BPM Stepper (60..200)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioBg)
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 40.dp)
                        .clickable { onAdjustBpm(-5) }
                        .testTag("bpm_minus_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.transport_bpm_minus),
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onAdjustBpm(1) }
                        .padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = "$bpm",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = NeonCyan
                    )
                    Text(
                        text = "BPM",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.sp,
                        color = TextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 40.dp)
                        .clickable { onAdjustBpm(5) }
                        .testTag("bpm_plus_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.transport_bpm_plus),
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // WAV Export + Menu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonCyan.copy(alpha = 0.16f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onExportWav)
                        .padding(horizontal = 10.dp)
                        .testTag("export_wav_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AudioFile,
                        contentDescription = stringResource(R.string.transport_export_wav),
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.transport_export_wav),
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("transport_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "Меню трека",
                            tint = TextSecondary
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = StudioSurfaceElevated
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.timeline_demo_track), color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = NeonCyan)
                            },
                            onClick = {
                                menuExpanded = false
                                onLoadDemo()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Темп -1 BPM", color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = TextSecondary)
                            },
                            onClick = {
                                menuExpanded = false
                                onAdjustBpm(-1)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Темп +1 BPM", color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = TextSecondary)
                            },
                            onClick = {
                                menuExpanded = false
                                onAdjustBpm(1)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.timeline_clear_all), color = StudioCrimson) },
                            leadingIcon = {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = null, tint = StudioCrimson)
                            },
                            onClick = {
                                menuExpanded = false
                                onClearAll()
                            }
                        )
                    }
                }
            }
        }

        // Row 2: Large thumb-friendly Play/Pause, Stop, Loop & Position Telemetry
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Play / Pause Primary Button
            val playBg = if (isPlaying) StudioEmerald else StudioEmerald.copy(alpha = 0.18f)
            val playFg = if (isPlaying) StudioBg else StudioEmerald
            Row(
                modifier = Modifier
                    .weight(1.35f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(playBg)
                    .border(1.dp, StudioEmerald.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onPlayPause)
                    .testTag("transport_play_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) {
                        stringResource(R.string.transport_pause)
                    } else {
                        stringResource(R.string.transport_play)
                    },
                    tint = playFg,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isPlaying) "PAUSE" else "PLAY",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = playFg
                )
            }

            // Stop Button
            Box(
                modifier = Modifier
                    .weight(0.85f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudioSurfaceBright)
                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onStop)
                    .testTag("transport_stop_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = stringResource(R.string.transport_stop),
                    tint = StudioCrimson,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Loop Button
            val loopBg = if (isLooping) StudioAmber.copy(alpha = 0.22f) else StudioSurfaceBright
            val loopBorder = if (isLooping) StudioAmber else StudioBorder
            val loopFg = if (isLooping) StudioAmber else TextSecondary
            Row(
                modifier = Modifier
                    .weight(1.05f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(loopBg)
                    .border(1.dp, loopBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleLoop)
                    .testTag("transport_loop_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Repeat,
                    contentDescription = stringResource(R.string.transport_loop),
                    tint = loopFg,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "LOOP",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = loopFg
                )
            }

            // Bar/Beat Live LCD Readout
            val curBar = (playheadBarPosition.toInt() + 1).coerceIn(1, totalBars)
            val curBeat = (((playheadBarPosition - playheadBarPosition.toInt()) * 4f).toInt() + 1).coerceIn(1, 4)
            Column(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioBg)
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = String.format("%02d.%d", curBar, curBeat),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isPlaying) StudioEmerald else TextPrimary
                )
                Text(
                    text = "/$totalBars",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
