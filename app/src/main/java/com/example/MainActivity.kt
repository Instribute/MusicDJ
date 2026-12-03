package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CellEditorOverlay
import com.example.ui.components.TimbrePickerSheet
import com.example.ui.components.TimelineGrid
import com.example.ui.components.TransportConsole
import com.example.ui.components.WavExportDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.SequencerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MyApplicationTheme {
                MusicDjApp()
            }
        }
    }
}

@Composable
fun MusicDjApp(
    viewModel: SequencerViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playheadBarPosition by viewModel.playheadBarPosition.collectAsStateWithLifecycle()
    val isBarPreviewPlaying by viewModel.isBarPreviewPlaying.collectAsStateWithLifecycle()
    val previewStep by viewModel.previewStep.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
    ) {
        // Main Sequencer Screen (Transport Console + Multi-Track Timeline Grid)
        Column(modifier = Modifier.fillMaxSize()) {
            TransportConsole(
                bpm = uiState.bpm,
                isPlaying = isPlaying,
                isLooping = uiState.isLooping,
                playheadBarPosition = playheadBarPosition,
                totalBars = uiState.totalBars,
                onPlayPause = viewModel::togglePlayPause,
                onStop = viewModel::stop,
                onToggleLoop = viewModel::toggleLoop,
                onAdjustBpm = viewModel::adjustBpm,
                onExportWav = { viewModel.exportWav(context) },
                onLoadDemo = viewModel::loadDemoTrack,
                onClearAll = viewModel::clearAllTracks
            )

            HorizontalDivider(color = StudioBorder, thickness = 1.dp)

            TimelineGrid(
                tracks = uiState.tracks,
                totalBars = uiState.totalBars,
                playheadBarPosition = playheadBarPosition,
                hasCopiedPattern = uiState.copiedPattern != null,
                onSeekBar = viewModel::seekToBar,
                onOpenTimbrePicker = viewModel::openTimbrePicker,
                onToggleMute = viewModel::toggleMute,
                onToggleSolo = viewModel::toggleSolo,
                onVolumeChange = viewModel::setTrackVolume,
                onOpenCellEditor = viewModel::openCellEditor,
                onCopyCell = viewModel::copyCell,
                onPasteCell = viewModel::pasteCell,
                onClearCell = viewModel::clearCell,
                onAddBars = { viewModel.addMoreBars(4) },
                onAddTrack = viewModel::addTrack,
                modifier = Modifier.weight(1f)
            )
        }

        // Full-Screen Hybrid Cell Editor Bottom Panel Overlay
        val editing = uiState.editingCell
        val editingTrack = editing?.let { uiState.trackById(it.trackId) }
        AnimatedVisibility(
            visible = editing != null && editingTrack != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            if (editing != null && editingTrack != null) {
                CellEditorOverlay(
                    editor = editing,
                    track = editingTrack,
                    isBarPreviewPlaying = isBarPreviewPlaying,
                    previewStep = previewStep,
                    onClose = viewModel::closeCellEditor,
                    onOpenTimbrePicker = { viewModel.openTimbrePicker(editingTrack.id) },
                    onSelectTab = viewModel::setEditorTab,
                    onSelectControllerMode = viewModel::setEditorControllerMode,
                    onSelectStep = viewModel::selectEditorStep,
                    onSelectSustain = viewModel::setEditorSustain,
                    onToggleAutoAdvance = viewModel::toggleAutoAdvanceStep,
                    onToggleShowAllLoops = viewModel::toggleShowAllLoops,
                    onApplyLoopPreset = viewModel::applyLoopPresetToDraft,
                    onClearDraft = viewModel::clearDraftPattern,
                    onTriggerAndRecordNote = viewModel::triggerAndRecordNote,
                    onToggleMatrixNote = viewModel::toggleNoteAtStep,
                    onUpdateNoteDuration = viewModel::updateNoteDuration,
                    onRemoveNote = viewModel::removeNoteAt,
                    onShiftOctave = viewModel::shiftPianoOctave,
                    onTogglePreview = viewModel::toggleBarPreview,
                    onSave = viewModel::saveEditorToTimeline
                )
            }
        }

        // Timbre Library Picker Bottom Sheet
        val pickerTrack = uiState.timbrePickerTrackId?.let { uiState.trackById(it) }
        if (pickerTrack != null) {
            TimbrePickerSheet(
                track = pickerTrack,
                canDeleteTrack = uiState.tracks.size > 1,
                onSelectTimbre = { timbre -> viewModel.selectTrackTimbre(pickerTrack.id, timbre) },
                onPreviewTimbre = viewModel::previewTimbreSample,
                onDeleteTrack = { viewModel.removeTrack(pickerTrack.id) },
                onDismiss = viewModel::closeTimbrePicker
            )
        }

        // WAV Export Progress / Confirmation / Share Dialog
        WavExportDialog(
            exportState = uiState.exportState,
            onDismiss = viewModel::dismissExportDialog
        )

        // Subtle Studio Toast Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = StudioSurfaceElevated,
                contentColor = TextPrimary,
                actionColor = NeonCyan
            )
        }
    }
}
