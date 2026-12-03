package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioSequencerEngine
import com.example.audio.WavExportResult
import com.example.audio.WavExporter
import com.example.model.BarPattern
import com.example.model.DrumPad
import com.example.model.InputControllerMode
import com.example.model.LoopPreset
import com.example.model.LoopPresetLibrary
import com.example.model.NoteEvent
import com.example.model.TimbreId
import com.example.model.TrackState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class CellEditorTab {
    LOOPS,
    MANUAL
}

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data object Exporting : ExportUiState
    data class Success(val result: WavExportResult) : ExportUiState
    data class Error(val message: String) : ExportUiState
}

data class CellEditorState(
    val trackId: Int,
    val barIndex: Int,
    val activeTab: CellEditorTab = CellEditorTab.LOOPS,
    val controllerMode: InputControllerMode = InputControllerMode.PIANO,
    val draftPattern: BarPattern = BarPattern(),
    val selectedStep: Int = 0,
    val selectedDurationSteps: Int = 2,
    val pianoOctave: Int = 4,
    val autoAdvanceStep: Boolean = false,
    val showAllLoops: Boolean = false
)

data class SequencerUiState(
    val tracks: List<TrackState> = LoopPresetLibrary.createDefaultEmptyTracks(),
    val bpm: Int = 120,
    val totalBars: Int = 16,
    val isLooping: Boolean = true,
    val copiedPattern: BarPattern? = null,
    val timbrePickerTrackId: Int? = null,
    val editingCell: CellEditorState? = null,
    val exportState: ExportUiState = ExportUiState.Idle,
    val statusMessage: String? = null
) {
    fun trackById(id: Int): TrackState? = tracks.firstOrNull { it.id == id }
}

class SequencerViewModel : ViewModel() {

    private val audioEngine = AudioSequencerEngine()

    private val _uiState = MutableStateFlow(SequencerUiState())
    val uiState: StateFlow<SequencerUiState> = _uiState.asStateFlow()

    val isPlaying: StateFlow<Boolean> = audioEngine.isPlaying
    val playheadBarPosition: StateFlow<Float> = audioEngine.playheadBarPosition
    val isBarPreviewPlaying: StateFlow<Boolean> = audioEngine.isBarPreviewPlaying
    val previewStep: StateFlow<Int> = audioEngine.previewStep

    init {
        syncEngineSnapshot()
    }

    private fun syncEngineSnapshot() {
        val s = _uiState.value
        audioEngine.updateSong(
            tracks = s.tracks,
            bpm = s.bpm,
            totalBars = s.totalBars,
            isLooping = s.isLooping
        )
    }

    // --- Transport Controls ---
    fun togglePlayPause() {
        audioEngine.ensureStarted()
        if (isPlaying.value) {
            audioEngine.pauseSong()
        } else {
            syncEngineSnapshot()
            audioEngine.playSong()
        }
    }

    fun stop() {
        audioEngine.stopSong()
    }

    fun toggleLoop() {
        _uiState.update { it.copy(isLooping = !it.isLooping) }
        syncEngineSnapshot()
    }

    fun adjustBpm(delta: Int) {
        setBpm(_uiState.value.bpm + delta)
    }

    fun setBpm(newBpm: Int) {
        val clamped = newBpm.coerceIn(60, 200)
        _uiState.update { it.copy(bpm = clamped) }
        syncEngineSnapshot()
    }

    fun seekToBar(barIndex: Int) {
        audioEngine.seekToBar(barIndex)
    }

    // --- Timeline & Track Controls ---
    fun addTrack() {
        val current = _uiState.value.tracks
        if (current.size >= 8) return
        val nextId = (current.maxOfOrNull { it.id } ?: 0) + 1
        val defaultTimbres = listOf(
            TimbreId.ELECTRONIC_808_KIT,
            TimbreId.ACID_SYNTH_BASS,
            TimbreId.ELECTRIC_PIANO,
            TimbreId.CLEAN_ELECTRIC_GUITAR,
            TimbreId.TRUMPET,
            TimbreId.STRINGS_ENSEMBLE,
            TimbreId.BRIGHT_LEAD,
            TimbreId.CHIPTUNE_SQUARE_LEAD
        )
        val pickedTimbre = defaultTimbres[current.size % defaultTimbres.size]
        val newTrack = TrackState(
            id = nextId,
            name = "Дорожка ${current.size + 1}",
            timbre = pickedTimbre,
            volume = 0.82f
        )
        _uiState.update { it.copy(tracks = it.tracks + newTrack) }
        syncEngineSnapshot()
    }

    fun removeTrack(trackId: Int) {
        if (_uiState.value.tracks.size <= 1) return
        _uiState.update { state ->
            val filtered = state.tracks.filterNot { it.id == trackId }
            state.copy(
                tracks = filtered,
                timbrePickerTrackId = if (state.timbrePickerTrackId == trackId) null else state.timbrePickerTrackId,
                editingCell = if (state.editingCell?.trackId == trackId) null else state.editingCell
            )
        }
        syncEngineSnapshot()
    }

    fun addMoreBars(count: Int = 4) {
        _uiState.update { it.copy(totalBars = (it.totalBars + count).coerceAtMost(64)) }
        syncEngineSnapshot()
    }

    fun toggleMute(trackId: Int) {
        _uiState.update { state ->
            state.copy(
                tracks = state.tracks.map { t ->
                    if (t.id == trackId) t.copy(isMuted = !t.isMuted) else t
                }
            )
        }
        syncEngineSnapshot()
    }

    fun toggleSolo(trackId: Int) {
        _uiState.update { state ->
            state.copy(
                tracks = state.tracks.map { t ->
                    if (t.id == trackId) t.copy(isSolo = !t.isSolo) else t
                }
            )
        }
        syncEngineSnapshot()
    }

    fun setTrackVolume(trackId: Int, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { state ->
            state.copy(
                tracks = state.tracks.map { t ->
                    if (t.id == trackId) t.copy(volume = clamped) else t
                }
            )
        }
        syncEngineSnapshot()
    }

    fun openTimbrePicker(trackId: Int) {
        audioEngine.ensureStarted()
        _uiState.update { it.copy(timbrePickerTrackId = trackId) }
    }

    fun closeTimbrePicker() {
        _uiState.update { it.copy(timbrePickerTrackId = null) }
    }

    fun selectTrackTimbre(trackId: Int, timbre: TimbreId) {
        _uiState.update { state ->
            state.copy(
                tracks = state.tracks.map { t ->
                    if (t.id == trackId) t.copy(timbre = timbre) else t
                },
                timbrePickerTrackId = null
            )
        }
        syncEngineSnapshot()
        // If editor is currently open on this track, live-update preview timbre too
        val editor = _uiState.value.editingCell
        if (editor != null && editor.trackId == trackId) {
            val vol = _uiState.value.trackById(trackId)?.volume ?: 0.85f
            audioEngine.updateBarPreviewPattern(timbre, editor.draftPattern, vol)
        }
        previewTimbreSample(timbre)
    }

    fun previewTimbreSample(timbre: TimbreId) {
        val testMidi = if (timbre.isDrumKit) {
            DrumPad.KICK.midiNote
        } else {
            (timbre.defaultOctave + 1) * 12 // C of default octave
        }
        val dur = if (timbre.isSustained) 4 else 2
        audioEngine.previewNote(timbre, testMidi, durationSteps = dur, volume = 0.85f)
    }

    // --- Quick Timeline Utilities ---
    fun copyCell(trackId: Int, barIndex: Int) {
        val pattern = _uiState.value.trackById(trackId)?.getBar(barIndex) ?: return
        if (pattern.isEmpty) return
        _uiState.update { it.copy(copiedPattern = pattern, statusMessage = "Ячейка скопирована") }
    }

    fun pasteCell(trackId: Int, barIndex: Int) {
        val copied = _uiState.value.copiedPattern ?: return
        updateCellPattern(trackId, barIndex, copied)
        _uiState.update { it.copy(statusMessage = "Вставлено в такт ${barIndex + 1}") }
    }

    fun clearCell(trackId: Int, barIndex: Int) {
        updateCellPattern(trackId, barIndex, BarPattern())
    }

    fun loadDemoTrack() {
        audioEngine.stopSong()
        _uiState.update {
            it.copy(
                tracks = LoopPresetLibrary.createDemoTracks(),
                bpm = 122,
                statusMessage = "Загружен демо-трек (5 дорожек)"
            )
        }
        syncEngineSnapshot()
    }

    fun clearAllTracks() {
        audioEngine.stopSong()
        _uiState.update { state ->
            state.copy(
                tracks = state.tracks.map { it.copy(bars = emptyMap()) },
                statusMessage = "Таймлайн очищен"
            )
        }
        syncEngineSnapshot()
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun updateCellPattern(trackId: Int, barIndex: Int, pattern: BarPattern) {
        _uiState.update { state ->
            state.copy(
                tracks = state.tracks.map { t ->
                    if (t.id == trackId) {
                        val updatedBars = t.bars.toMutableMap()
                        if (pattern.isEmpty) {
                            updatedBars.remove(barIndex)
                        } else {
                            updatedBars[barIndex] = pattern
                        }
                        t.copy(bars = updatedBars)
                    } else t
                }
            )
        }
        syncEngineSnapshot()
    }

    // --- Hybrid Cell Editor ---
    fun openCellEditor(trackId: Int, barIndex: Int) {
        audioEngine.ensureStarted()
        audioEngine.pauseSong()
        val track = _uiState.value.trackById(trackId) ?: return
        val existing = track.getBar(barIndex)
        val initialTab = if (!existing.isEmpty && existing.presetName == null) {
            CellEditorTab.MANUAL
        } else {
            CellEditorTab.LOOPS
        }
        val defaultDuration = if (track.timbre.isSustained) 4 else 2
        _uiState.update {
            it.copy(
                editingCell = CellEditorState(
                    trackId = trackId,
                    barIndex = barIndex,
                    activeTab = initialTab,
                    controllerMode = track.timbre.defaultController,
                    draftPattern = existing,
                    selectedStep = 0,
                    selectedDurationSteps = defaultDuration,
                    pianoOctave = track.timbre.defaultOctave.coerceIn(2, 5)
                )
            )
        }
    }

    fun closeCellEditor() {
        audioEngine.stopBarPreview()
        _uiState.update { it.copy(editingCell = null) }
    }

    fun setEditorTab(tab: CellEditorTab) {
        _uiState.update { s ->
            s.copy(editingCell = s.editingCell?.copy(activeTab = tab))
        }
    }

    fun setEditorControllerMode(mode: InputControllerMode) {
        // Completely independent of the track's selected timbre!
        _uiState.update { s ->
            s.copy(editingCell = s.editingCell?.copy(controllerMode = mode))
        }
    }

    fun selectEditorStep(step: Int) {
        val clamped = step.coerceIn(0, 15)
        _uiState.update { s ->
            s.copy(editingCell = s.editingCell?.copy(selectedStep = clamped))
        }
    }

    fun setEditorSustain(durationSteps: Int) {
        val clamped = durationSteps.coerceIn(1, 16)
        _uiState.update { s ->
            s.copy(editingCell = s.editingCell?.copy(selectedDurationSteps = clamped))
        }
    }

    fun shiftPianoOctave(delta: Int) {
        _uiState.update { s ->
            val ed = s.editingCell ?: return@update s
            s.copy(editingCell = ed.copy(pianoOctave = (ed.pianoOctave + delta).coerceIn(2, 5)))
        }
    }

    fun toggleAutoAdvanceStep() {
        _uiState.update { s ->
            val ed = s.editingCell ?: return@update s
            s.copy(editingCell = ed.copy(autoAdvanceStep = !ed.autoAdvanceStep))
        }
    }

    fun toggleShowAllLoops() {
        _uiState.update { s ->
            val ed = s.editingCell ?: return@update s
            s.copy(editingCell = ed.copy(showAllLoops = !ed.showAllLoops))
        }
    }

    fun applyLoopPresetToDraft(preset: LoopPreset) {
        val editor = _uiState.value.editingCell ?: return
        val track = _uiState.value.trackById(editor.trackId) ?: return
        val newPattern = preset.toBarPattern()
        _uiState.update { s ->
            s.copy(editingCell = s.editingCell?.copy(draftPattern = newPattern))
        }
        // Instant preview with the track's currently selected timbre!
        audioEngine.startBarPreview(
            timbre = track.timbre,
            pattern = newPattern,
            volume = track.volume,
            loop = false
        )
    }

    fun clearDraftPattern() {
        audioEngine.stopBarPreview()
        _uiState.update { s ->
            s.copy(editingCell = s.editingCell?.copy(draftPattern = BarPattern()))
        }
    }

    /**
     * Triggered from Interactive Piano Keyboard, Guitar Fretboard, or Live Drum Pads:
     * immediately plays the note in the track's current timbre AND toggles/records it into selectedStep.
     */
    fun triggerAndRecordNote(midiNote: Int) {
        val editor = _uiState.value.editingCell ?: return
        val track = _uiState.value.trackById(editor.trackId) ?: return
        val step = editor.selectedStep
        val dur = editor.selectedDurationSteps.coerceIn(1, 16 - step)

        audioEngine.previewNote(
            timbre = track.timbre,
            midiNote = midiNote,
            durationSteps = dur,
            volume = track.volume
        )

        val currentNotes = editor.draftPattern.notes
        val existing = currentNotes.firstOrNull { it.clampedStep == step && it.midiNote == midiNote }
        val updatedNotes = if (existing != null) {
            currentNotes.filterNot { it.clampedStep == step && it.midiNote == midiNote }
        } else {
            currentNotes + NoteEvent(step = step, midiNote = midiNote, durationSteps = dur)
        }
        val newPattern = BarPattern(notes = updatedNotes, presetName = null)
        val nextStep = if (existing == null && editor.autoAdvanceStep) {
            (step + dur.coerceAtMost(4)) % 16
        } else {
            step
        }

        _uiState.update { s ->
            s.copy(
                editingCell = s.editingCell?.copy(
                    draftPattern = newPattern,
                    selectedStep = nextStep
                )
            )
        }
        audioEngine.updateBarPreviewPattern(track.timbre, newPattern, track.volume)
    }

    /**
     * Triggered from direct step-grid taps (Drum Matrix or Piano Roll cells).
     */
    fun toggleNoteAtStep(step: Int, midiNote: Int, durationSteps: Int? = null) {
        val editor = _uiState.value.editingCell ?: return
        val track = _uiState.value.trackById(editor.trackId) ?: return
        val clampedStep = step.coerceIn(0, 15)
        val dur = (durationSteps ?: editor.selectedDurationSteps).coerceIn(1, 16 - clampedStep)

        val currentNotes = editor.draftPattern.notes
        val existing = currentNotes.firstOrNull { it.clampedStep == clampedStep && it.midiNote == midiNote }
        val updatedNotes = if (existing != null) {
            currentNotes.filterNot { it.clampedStep == clampedStep && it.midiNote == midiNote }
        } else {
            audioEngine.previewNote(track.timbre, midiNote, durationSteps = dur, volume = track.volume)
            currentNotes + NoteEvent(step = clampedStep, midiNote = midiNote, durationSteps = dur)
        }
        val newPattern = BarPattern(notes = updatedNotes, presetName = null)
        _uiState.update { s ->
            s.copy(
                editingCell = s.editingCell?.copy(
                    draftPattern = newPattern,
                    selectedStep = clampedStep
                )
            )
        }
        audioEngine.updateBarPreviewPattern(track.timbre, newPattern, track.volume)
    }

    /**
     * Adjusts the sustain length (in steps) of an existing note so brass, strings, pads,
     * and guitars ring smoothly across multiple steps.
     */
    fun updateNoteDuration(step: Int, midiNote: Int, newDurationSteps: Int) {
        val editor = _uiState.value.editingCell ?: return
        val track = _uiState.value.trackById(editor.trackId) ?: return
        val maxDur = 16 - step.coerceIn(0, 15)
        val clampedDur = newDurationSteps.coerceIn(1, maxDur)
        val updatedNotes = editor.draftPattern.notes.map { n ->
            if (n.clampedStep == step && n.midiNote == midiNote) {
                n.copy(durationSteps = clampedDur)
            } else n
        }
        val newPattern = BarPattern(notes = updatedNotes, presetName = null)
        _uiState.update { s ->
            s.copy(editingCell = s.editingCell?.copy(draftPattern = newPattern))
        }
        audioEngine.updateBarPreviewPattern(track.timbre, newPattern, track.volume)
        audioEngine.previewNote(track.timbre, midiNote, durationSteps = clampedDur, volume = track.volume)
    }

    fun removeNoteAt(step: Int, midiNote: Int) {
        val editor = _uiState.value.editingCell ?: return
        val track = _uiState.value.trackById(editor.trackId) ?: return
        val updatedNotes = editor.draftPattern.notes.filterNot {
            it.clampedStep == step && it.midiNote == midiNote
        }
        val newPattern = BarPattern(notes = updatedNotes, presetName = null)
        _uiState.update { s ->
            s.copy(editingCell = s.editingCell?.copy(draftPattern = newPattern))
        }
        audioEngine.updateBarPreviewPattern(track.timbre, newPattern, track.volume)
    }

    fun toggleBarPreview() {
        val editor = _uiState.value.editingCell ?: return
        val track = _uiState.value.trackById(editor.trackId) ?: return
        if (isBarPreviewPlaying.value) {
            audioEngine.stopBarPreview()
        } else {
            audioEngine.startBarPreview(
                timbre = track.timbre,
                pattern = editor.draftPattern,
                volume = track.volume,
                loop = true
            )
        }
    }

    fun saveEditorToTimeline() {
        val editor = _uiState.value.editingCell ?: return
        audioEngine.stopBarPreview()
        updateCellPattern(editor.trackId, editor.barIndex, editor.draftPattern)
        _uiState.update {
            it.copy(
                editingCell = null,
                statusMessage = "Такт ${editor.barIndex + 1} сохранён"
            )
        }
    }

    // --- Offline WAV Export ---
    fun exportWav(context: Context) {
        if (_uiState.value.exportState is ExportUiState.Exporting) return
        audioEngine.pauseSong()
        audioEngine.stopBarPreview()
        val snap = _uiState.value
        _uiState.update { it.copy(exportState = ExportUiState.Exporting) }

        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    WavExporter.exportToDevice(
                        context = context.applicationContext,
                        tracks = snap.tracks,
                        bpm = snap.bpm,
                        totalBars = snap.totalBars
                    )
                }
                _uiState.update { it.copy(exportState = ExportUiState.Success(result)) }
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(exportState = ExportUiState.Error(t.message ?: "Ошибка экспорта WAV"))
                }
            }
        }
    }

    fun dismissExportDialog() {
        _uiState.update { it.copy(exportState = ExportUiState.Idle) }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
