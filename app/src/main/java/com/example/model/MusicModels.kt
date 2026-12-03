package com.example.model

import kotlin.math.pow

enum class TimbreCategory(
    val titleRu: String,
    val shortTitleRu: String,
    val accentHex: Long
) {
    KEYS("Клавишные", "Клавиши", 0xFF38BDF8),
    GUITARS("Гитары", "Гитары", 0xFFFB923C),
    BASS("Бас", "Бас", 0xFFA855F7),
    BRASS_STRINGS("Духовые и Струнные", "Оркестр", 0xFFF43F5E),
    DRUMS("Ударные (наборы)", "Ударные", 0xFF22C55E),
    RETRO("Ретро / Chiptune", "8-bit", 0xFFFACC15)
}

enum class InputControllerMode(val titleRu: String) {
    PIANO("Пианино"),
    GUITAR("Гитара"),
    DRUMS("Драм-пэды")
}

enum class DrumPad(
    val midiNote: Int,
    val label: String,
    val shortLabel: String,
    val accentHex: Long
) {
    CRASH(49, "Crash", "CR", 0xFFFACC15),
    TOM(45, "Tom", "TM", 0xFFFB923C),
    CLAP(39, "Clap", "CP", 0xFFF43F5E),
    HIHAT_OPEN(46, "Hi-Hat Open", "HO", 0xFF38BDF8),
    HIHAT_CLOSED(42, "Hi-Hat Closed", "HC", 0xFF00E5FF),
    SNARE(38, "Snare", "SN", 0xFFA855F7),
    KICK(36, "Kick", "KK", 0xFF22C55E);

    companion object {
        fun fromMidi(midiNote: Int): DrumPad {
            return entries.firstOrNull { it.midiNote == midiNote }
                ?: when (midiNote % 7) {
                    0 -> KICK
                    1 -> SNARE
                    2 -> HIHAT_CLOSED
                    3 -> HIHAT_OPEN
                    4 -> CLAP
                    5 -> TOM
                    else -> CRASH
                }
        }
    }
}

enum class TimbreId(
    val displayName: String,
    val shortName: String,
    val category: TimbreCategory,
    val defaultOctave: Int,
    val defaultController: InputControllerMode,
    val isSustained: Boolean = false
) {
    // 1. Клавишные (5)
    ACOUSTIC_PIANO("Acoustic Piano", "Piano", TimbreCategory.KEYS, 4, InputControllerMode.PIANO, false),
    ELECTRIC_PIANO("Electric Piano (Rhodes)", "Rhodes", TimbreCategory.KEYS, 4, InputControllerMode.PIANO, true),
    CHURCH_ORGAN("Church Organ", "Organ", TimbreCategory.KEYS, 4, InputControllerMode.PIANO, true),
    SYNTH_PAD("Synth Pad", "Pad", TimbreCategory.KEYS, 4, InputControllerMode.PIANO, true),
    BRIGHT_LEAD("Bright Lead", "Lead", TimbreCategory.KEYS, 4, InputControllerMode.PIANO, true),

    // 2. Гитары (3)
    ACOUSTIC_GUITAR("Acoustic Guitar", "Ac.Gtr", TimbreCategory.GUITARS, 3, InputControllerMode.GUITAR, false),
    CLEAN_ELECTRIC_GUITAR("Clean Electric Guitar", "Cln.Gtr", TimbreCategory.GUITARS, 3, InputControllerMode.GUITAR, true),
    OVERDRIVE_GUITAR("Overdrive/Distortion Guitar", "Dist.Gtr", TimbreCategory.GUITARS, 3, InputControllerMode.GUITAR, true),

    // 3. Бас (4)
    FINGERED_BASS("Fingered Bass", "Fng.Bass", TimbreCategory.BASS, 2, InputControllerMode.PIANO, true),
    SLAP_BASS("Slap Bass", "Slap Bass", TimbreCategory.BASS, 2, InputControllerMode.PIANO, false),
    SUB_BASS("Sub Bass", "Sub Bass", TimbreCategory.BASS, 2, InputControllerMode.PIANO, true),
    ACID_SYNTH_BASS("Acid Synth Bass", "Acid 303", TimbreCategory.BASS, 2, InputControllerMode.PIANO, true),

    // 4. Духовые и Струнные (7)
    TRUMPET("Trumpet", "Trumpet", TimbreCategory.BRASS_STRINGS, 4, InputControllerMode.PIANO, true),
    SAXOPHONE("Saxophone", "Sax", TimbreCategory.BRASS_STRINGS, 4, InputControllerMode.PIANO, true),
    BRASS_SECTION("Brass Section", "Brass", TimbreCategory.BRASS_STRINGS, 4, InputControllerMode.PIANO, true),
    FLUTE("Flute", "Flute", TimbreCategory.BRASS_STRINGS, 5, InputControllerMode.PIANO, true),
    STRINGS_ENSEMBLE("Strings Ensemble", "Strings", TimbreCategory.BRASS_STRINGS, 4, InputControllerMode.PIANO, true),
    CELLO("Cello", "Cello", TimbreCategory.BRASS_STRINGS, 3, InputControllerMode.PIANO, true),
    PIZZICATO("Pizzicato", "Pizz", TimbreCategory.BRASS_STRINGS, 4, InputControllerMode.PIANO, false),

    // 5. Ударные (4)
    STANDARD_ROCK_KIT("Standard Rock Kit", "Rock Kit", TimbreCategory.DRUMS, 3, InputControllerMode.DRUMS, false),
    ELECTRONIC_808_KIT("Electronic 808/909 Kit", "808/909", TimbreCategory.DRUMS, 3, InputControllerMode.DRUMS, false),
    HIPHOP_KIT("Hip-Hop Kit", "Hip-Hop", TimbreCategory.DRUMS, 3, InputControllerMode.DRUMS, false),
    PERCUSSION_KIT("Percussion", "Percuss.", TimbreCategory.DRUMS, 3, InputControllerMode.DRUMS, false),

    // 6. Ретро / Chiptune (3)
    CHIPTUNE_SQUARE_LEAD("8-bit Square Lead", "8-bit Sq", TimbreCategory.RETRO, 4, InputControllerMode.PIANO, true),
    NES_TRIANGLE_BASS("NES Triangle Bass", "NES Bass", TimbreCategory.RETRO, 2, InputControllerMode.PIANO, true),
    RETRO_SFX("Retro SFX", "Retro SFX", TimbreCategory.RETRO, 4, InputControllerMode.PIANO, false);

    val isDrumKit: Boolean
        get() = category == TimbreCategory.DRUMS

    companion object {
        fun byCategory(category: TimbreCategory): List<TimbreId> =
            entries.filter { it.category == category }
    }
}

data class NoteEvent(
    val step: Int,          // 0..15
    val midiNote: Int,      // 24..96 (or DrumPad midiNote)
    val durationSteps: Int = 1, // 1..(16 - step)
    val velocity: Float = 0.85f
) {
    val clampedStep: Int get() = step.coerceIn(0, 15)
    val clampedDuration: Int get() = durationSteps.coerceIn(1, 16 - clampedStep)
}

data class BarPattern(
    val notes: List<NoteEvent> = emptyList(),
    val presetName: String? = null
) {
    val isEmpty: Boolean get() = notes.isEmpty()
}

data class TrackState(
    val id: Int,
    val name: String,
    val timbre: TimbreId,
    val isMuted: Boolean = false,
    val isSolo: Boolean = false,
    val volume: Float = 0.85f,
    val bars: Map<Int, BarPattern> = emptyMap()
) {
    fun getBar(barIndex: Int): BarPattern = bars[barIndex] ?: BarPattern()
}

data class GuitarStringSpec(
    val stringNumber: Int, // 1 (high E) .. 6 (low E)
    val label: String,
    val openMidi: Int
)

object MidiUtils {
    private val NOTE_NAMES = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    // Standard E A D G B E tuning, displayed top-to-bottom as high E1 to low E6 (classic tab/fretboard view)
    val STANDARD_GUITAR_STRINGS = listOf(
        GuitarStringSpec(1, "E4", 64),
        GuitarStringSpec(2, "B3", 59),
        GuitarStringSpec(3, "G3", 55),
        GuitarStringSpec(4, "D3", 50),
        GuitarStringSpec(5, "A2", 45),
        GuitarStringSpec(6, "E2", 40)
    )

    fun midiToFrequency(midiNote: Int): Double {
        return 440.0 * 2.0.pow((midiNote - 69) / 12.0)
    }

    fun midiToName(midiNote: Int): String {
        val pitchClass = ((midiNote % 12) + 12) % 12
        val octave = (midiNote / 12) - 1
        return "${NOTE_NAMES[pitchClass]}$octave"
    }

    fun isBlackKey(midiNote: Int): Boolean {
        return when (((midiNote % 12) + 12) % 12) {
            1, 3, 6, 8, 10 -> true
            else -> false
        }
    }
}
