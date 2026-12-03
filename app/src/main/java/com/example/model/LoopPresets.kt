package com.example.model

data class LoopPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val recommendedCategory: TimbreCategory,
    val notes: List<NoteEvent>
) {
    fun toBarPattern(): BarPattern = BarPattern(notes = notes, presetName = name)
}

object LoopPresetLibrary {

    private val drumLoops = listOf(
        LoopPreset(
            id = "drum_rock_basic",
            name = "Rock Drive",
            subtitle = "Классический рок-бит 4/4",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(0, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(2, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(4, DrumPad.SNARE.midiNote),
                NoteEvent(4, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(6, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(8, DrumPad.KICK.midiNote),
                NoteEvent(8, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(10, DrumPad.KICK.midiNote),
                NoteEvent(10, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(12, DrumPad.SNARE.midiNote),
                NoteEvent(12, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(14, DrumPad.HIHAT_OPEN.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_house",
            name = "4-on-Floor House",
            subtitle = "Прямая бочка + off-beat хэт",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(2, DrumPad.HIHAT_OPEN.midiNote),
                NoteEvent(4, DrumPad.KICK.midiNote),
                NoteEvent(4, DrumPad.CLAP.midiNote),
                NoteEvent(6, DrumPad.HIHAT_OPEN.midiNote),
                NoteEvent(8, DrumPad.KICK.midiNote),
                NoteEvent(10, DrumPad.HIHAT_OPEN.midiNote),
                NoteEvent(12, DrumPad.KICK.midiNote),
                NoteEvent(12, DrumPad.CLAP.midiNote),
                NoteEvent(14, DrumPad.HIHAT_OPEN.midiNote),
                NoteEvent(15, DrumPad.HIHAT_CLOSED.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_boombap",
            name = "Boom-Bap 90s",
            subtitle = "Качающий хип-хоп грув",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(0, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(2, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(4, DrumPad.SNARE.midiNote),
                NoteEvent(4, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(6, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(7, DrumPad.KICK.midiNote),
                NoteEvent(8, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(10, DrumPad.KICK.midiNote),
                NoteEvent(10, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(12, DrumPad.SNARE.midiNote),
                NoteEvent(12, DrumPad.CLAP.midiNote, velocity = 0.65f),
                NoteEvent(14, DrumPad.HIHAT_OPEN.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_trap",
            name = "Trap Hi-Hat Roll",
            subtitle = "Быстрые хэты и глубокий 808",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(0, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(2, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(3, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(4, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(6, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(8, DrumPad.SNARE.midiNote),
                NoteEvent(8, DrumPad.CLAP.midiNote),
                NoteEvent(8, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(10, DrumPad.KICK.midiNote),
                NoteEvent(10, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(12, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(13, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(14, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(15, DrumPad.HIHAT_OPEN.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_breakbeat",
            name = "Funk Breakbeat",
            subtitle = "Ломаный синкопированный ритм",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(0, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(2, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(4, DrumPad.SNARE.midiNote),
                NoteEvent(6, DrumPad.HIHAT_OPEN.midiNote),
                NoteEvent(7, DrumPad.SNARE.midiNote, velocity = 0.55f),
                NoteEvent(9, DrumPad.SNARE.midiNote, velocity = 0.55f),
                NoteEvent(10, DrumPad.KICK.midiNote),
                NoteEvent(12, DrumPad.SNARE.midiNote),
                NoteEvent(14, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(15, DrumPad.KICK.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_reggaeton",
            name = "Dembow / Reggaeton",
            subtitle = "Латинский танцевальный пульс",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(3, DrumPad.SNARE.midiNote),
                NoteEvent(4, DrumPad.KICK.midiNote),
                NoteEvent(6, DrumPad.SNARE.midiNote),
                NoteEvent(8, DrumPad.KICK.midiNote),
                NoteEvent(11, DrumPad.SNARE.midiNote),
                NoteEvent(12, DrumPad.KICK.midiNote),
                NoteEvent(14, DrumPad.SNARE.midiNote),
                NoteEvent(0, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(4, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(8, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(12, DrumPad.HIHAT_CLOSED.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_dnb",
            name = "Drum & Bass",
            subtitle = "Быстрый джангл-рисунок",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(0, DrumPad.CRASH.midiNote, velocity = 0.7f),
                NoteEvent(2, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(4, DrumPad.SNARE.midiNote),
                NoteEvent(6, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(8, DrumPad.HIHAT_OPEN.midiNote),
                NoteEvent(10, DrumPad.KICK.midiNote),
                NoteEvent(12, DrumPad.SNARE.midiNote),
                NoteEvent(14, DrumPad.HIHAT_CLOSED.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_fill",
            name = "Tom & Snare Fill",
            subtitle = "Сбивка для перехода между частями",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(4, DrumPad.SNARE.midiNote),
                NoteEvent(6, DrumPad.SNARE.midiNote),
                NoteEvent(8, DrumPad.TOM.midiNote),
                NoteEvent(9, DrumPad.TOM.midiNote),
                NoteEvent(10, DrumPad.SNARE.midiNote),
                NoteEvent(11, DrumPad.SNARE.midiNote),
                NoteEvent(12, DrumPad.TOM.midiNote),
                NoteEvent(13, DrumPad.TOM.midiNote),
                NoteEvent(14, DrumPad.SNARE.midiNote),
                NoteEvent(15, DrumPad.CRASH.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_perc_groove",
            name = "Tribal Percussion",
            subtitle = "Ритмическая перкуссия и томы",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(2, DrumPad.TOM.midiNote),
                NoteEvent(3, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(5, DrumPad.TOM.midiNote),
                NoteEvent(6, DrumPad.CLAP.midiNote),
                NoteEvent(8, DrumPad.KICK.midiNote),
                NoteEvent(10, DrumPad.TOM.midiNote),
                NoteEvent(11, DrumPad.HIHAT_OPEN.midiNote),
                NoteEvent(14, DrumPad.CLAP.midiNote),
                NoteEvent(15, DrumPad.TOM.midiNote)
            )
        ),
        LoopPreset(
            id = "drum_techno",
            name = "Minimal Techno",
            subtitle = "Жёсткий клубный драйв",
            recommendedCategory = TimbreCategory.DRUMS,
            notes = listOf(
                NoteEvent(0, DrumPad.KICK.midiNote),
                NoteEvent(2, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(4, DrumPad.KICK.midiNote),
                NoteEvent(6, DrumPad.HIHAT_OPEN.midiNote),
                NoteEvent(8, DrumPad.KICK.midiNote),
                NoteEvent(10, DrumPad.HIHAT_CLOSED.midiNote),
                NoteEvent(12, DrumPad.KICK.midiNote),
                NoteEvent(12, DrumPad.CLAP.midiNote),
                NoteEvent(14, DrumPad.HIHAT_OPEN.midiNote)
            )
        )
    )

    private val bassLoops = listOf(
        LoopPreset(
            id = "bass_octave",
            name = "Disco Octave Pump",
            subtitle = "Октавный кач A1–A2",
            recommendedCategory = TimbreCategory.BASS,
            notes = listOf(
                NoteEvent(0, 33, 2), NoteEvent(2, 45, 2),
                NoteEvent(4, 33, 2), NoteEvent(6, 45, 2),
                NoteEvent(8, 36, 2), NoteEvent(10, 48, 2),
                NoteEvent(12, 38, 2), NoteEvent(14, 50, 2)
            )
        ),
        LoopPreset(
            id = "bass_acid",
            name = "Acid 303 Squelch",
            subtitle = "Кислотная 16-шаговая линия",
            recommendedCategory = TimbreCategory.BASS,
            notes = listOf(
                NoteEvent(0, 33, 2), NoteEvent(3, 33, 1),
                NoteEvent(4, 45, 2), NoteEvent(6, 40, 2),
                NoteEvent(8, 33, 2), NoteEvent(10, 43, 1),
                NoteEvent(11, 45, 2), NoteEvent(14, 36, 2)
            )
        ),
        LoopPreset(
            id = "bass_sub_drop",
            name = "Deep Sub Sustain",
            subtitle = "Протяжный глубокий бас",
            recommendedCategory = TimbreCategory.BASS,
            notes = listOf(
                NoteEvent(0, 33, 6),
                NoteEvent(6, 36, 4),
                NoteEvent(10, 40, 6)
            )
        ),
        LoopPreset(
            id = "bass_funk_slap",
            name = "Funk Slap Line",
            subtitle = "Синкопированный фанк-бас",
            recommendedCategory = TimbreCategory.BASS,
            notes = listOf(
                NoteEvent(0, 33, 2), NoteEvent(3, 45, 1),
                NoteEvent(4, 36, 1), NoteEvent(6, 38, 2),
                NoteEvent(8, 40, 1), NoteEvent(10, 33, 2),
                NoteEvent(12, 43, 1), NoteEvent(14, 45, 2)
            )
        ),
        LoopPreset(
            id = "bass_walking",
            name = "Walking Jazz Bass",
            subtitle = "Четвертной шагающий бас",
            recommendedCategory = TimbreCategory.BASS,
            notes = listOf(
                NoteEvent(0, 33, 4),
                NoteEvent(4, 36, 4),
                NoteEvent(8, 38, 4),
                NoteEvent(12, 40, 4)
            )
        ),
        LoopPreset(
            id = "bass_rock_8th",
            name = "Rock 8th Pulse",
            subtitle = "Плотные восьмые ноты",
            recommendedCategory = TimbreCategory.BASS,
            notes = listOf(
                NoteEvent(0, 33, 2), NoteEvent(2, 33, 2),
                NoteEvent(4, 33, 2), NoteEvent(6, 33, 2),
                NoteEvent(8, 36, 2), NoteEvent(10, 36, 2),
                NoteEvent(12, 38, 2), NoteEvent(14, 40, 2)
            )
        ),
        LoopPreset(
            id = "bass_synthwave",
            name = "Synthwave 16th Arp",
            subtitle = "Пульсация в стиле 80-х",
            recommendedCategory = TimbreCategory.BASS,
            notes = (0 until 16).map { s ->
                val pitch = when {
                    s < 8 -> 33
                    s < 12 -> 36
                    else -> 38
                }
                NoteEvent(s, pitch, 1, if (s % 4 == 0) 0.95f else 0.72f)
            }
        ),
        LoopPreset(
            id = "bass_reggae_dub",
            name = "Dub Reggae Bass",
            subtitle = "Мягкий синкопированный даб",
            recommendedCategory = TimbreCategory.BASS,
            notes = listOf(
                NoteEvent(0, 33, 3),
                NoteEvent(6, 40, 2),
                NoteEvent(8, 36, 4),
                NoteEvent(14, 38, 2)
            )
        ),
        LoopPreset(
            id = "bass_house_bounce",
            name = "House Offbeat Bounce",
            subtitle = "Пружинистый хаус-бас",
            recommendedCategory = TimbreCategory.BASS,
            notes = listOf(
                NoteEvent(2, 33, 2), NoteEvent(6, 33, 2),
                NoteEvent(10, 36, 2), NoteEvent(14, 38, 2)
            )
        )
    )

    private val keysLoops = listOf(
        LoopPreset(
            id = "keys_am_chords",
            name = "Am7–F–G Chords",
            subtitle = "Тёплые аккорды с сустейном",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                // Am7 on step 0..7
                NoteEvent(0, 57, 8), NoteEvent(0, 60, 8), NoteEvent(0, 64, 8), NoteEvent(0, 67, 8),
                // Fmaj7 on step 8..11
                NoteEvent(8, 53, 4), NoteEvent(8, 57, 4), NoteEvent(8, 60, 4), NoteEvent(8, 64, 4),
                // G on step 12..15
                NoteEvent(12, 55, 4), NoteEvent(12, 59, 4), NoteEvent(12, 62, 4), NoteEvent(12, 67, 4)
            )
        ),
        LoopPreset(
            id = "keys_house_stabs",
            name = "House Piano Stabs",
            subtitle = "Ритмичные клубные аккорды",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                NoteEvent(0, 60, 2), NoteEvent(0, 64, 2), NoteEvent(0, 67, 2),
                NoteEvent(3, 60, 2), NoteEvent(3, 64, 2), NoteEvent(3, 67, 2),
                NoteEvent(6, 57, 2), NoteEvent(6, 60, 2), NoteEvent(6, 64, 2),
                NoteEvent(10, 59, 2), NoteEvent(10, 62, 2), NoteEvent(10, 67, 2),
                NoteEvent(14, 60, 2), NoteEvent(14, 64, 2), NoteEvent(14, 69, 2)
            )
        ),
        LoopPreset(
            id = "keys_arp_dream",
            name = "Dreamy Arp 16th",
            subtitle = "Переливчатое арпеджио Am",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                NoteEvent(0, 57, 2), NoteEvent(2, 60, 2), NoteEvent(4, 64, 2), NoteEvent(6, 69, 2),
                NoteEvent(8, 67, 2), NoteEvent(10, 64, 2), NoteEvent(12, 60, 2), NoteEvent(14, 64, 2)
            )
        ),
        LoopPreset(
            id = "keys_pad_swell",
            name = "Ambient Pad Swell",
            subtitle = "Плавный 16-шаговый пэд",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                NoteEvent(0, 57, 16, 0.75f),
                NoteEvent(0, 64, 16, 0.75f),
                NoteEvent(0, 67, 16, 0.75f),
                NoteEvent(0, 72, 16, 0.65f)
            )
        ),
        LoopPreset(
            id = "keys_melody_hook",
            name = "Neon Synth Hook",
            subtitle = "Запоминающийся лид-мотив",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                NoteEvent(0, 69, 3), NoteEvent(3, 72, 2),
                NoteEvent(6, 74, 2), NoteEvent(8, 76, 4),
                NoteEvent(12, 74, 2), NoteEvent(14, 72, 2)
            )
        ),
        LoopPreset(
            id = "keys_lofi_rhodes",
            name = "Lo-Fi Rhodes Vibe",
            subtitle = "Джазовые септаккорды",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                NoteEvent(0, 57, 6), NoteEvent(0, 60, 6), NoteEvent(0, 64, 6), NoteEvent(0, 67, 6),
                NoteEvent(8, 53, 6), NoteEvent(8, 57, 6), NoteEvent(8, 60, 6), NoteEvent(8, 64, 6),
                NoteEvent(14, 62, 2), NoteEvent(14, 67, 2)
            )
        ),
        LoopPreset(
            id = "keys_organ_gospel",
            name = "Cathedral Organ",
            subtitle = "Мощная органная гармония",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                NoteEvent(0, 45, 8), NoteEvent(0, 57, 8), NoteEvent(0, 60, 8), NoteEvent(0, 64, 8),
                NoteEvent(8, 43, 8), NoteEvent(8, 55, 8), NoteEvent(8, 59, 8), NoteEvent(8, 62, 8)
            )
        ),
        LoopPreset(
            id = "keys_trance_lead",
            name = "Euphoric Lead",
            subtitle = "Яркий танцевальный рифф",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                NoteEvent(0, 69, 2), NoteEvent(2, 69, 1), NoteEvent(3, 72, 2),
                NoteEvent(6, 71, 2), NoteEvent(8, 69, 2), NoteEvent(10, 67, 2),
                NoteEvent(12, 64, 4)
            )
        ),
        LoopPreset(
            id = "keys_minimal_plink",
            name = "Minimal Pluck",
            subtitle = "Лёгкий ритмичный перебор",
            recommendedCategory = TimbreCategory.KEYS,
            notes = listOf(
                NoteEvent(0, 64, 1), NoteEvent(3, 67, 1), NoteEvent(6, 69, 2),
                NoteEvent(8, 72, 1), NoteEvent(11, 69, 1), NoteEvent(14, 67, 2)
            )
        )
    )

    private val guitarLoops = listOf(
        LoopPreset(
            id = "gtr_power_riff",
            name = "Rock Power Chords",
            subtitle = "Энергичный рифф квинтами A5–C5–D5",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(0, 45, 3), NoteEvent(0, 52, 3),
                NoteEvent(3, 45, 2), NoteEvent(3, 52, 2),
                NoteEvent(6, 48, 2), NoteEvent(6, 55, 2),
                NoteEvent(8, 50, 4), NoteEvent(8, 57, 4),
                NoteEvent(12, 48, 2), NoteEvent(12, 55, 2),
                NoteEvent(14, 43, 2), NoteEvent(14, 50, 2)
            )
        ),
        LoopPreset(
            id = "gtr_acoustic_finger",
            name = "Acoustic Fingerpick",
            subtitle = "Перебор Am по 6 струнам",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(0, 45, 4), NoteEvent(2, 52, 2), NoteEvent(4, 57, 2), NoteEvent(6, 60, 2),
                NoteEvent(8, 64, 2), NoteEvent(10, 60, 2), NoteEvent(12, 57, 2), NoteEvent(14, 52, 2)
            )
        ),
        LoopPreset(
            id = "gtr_funk_skank",
            name = "Funk Clean Chop",
            subtitle = "Синкопированный чистый чёс",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(2, 57, 1), NoteEvent(2, 60, 1), NoteEvent(2, 64, 1),
                NoteEvent(6, 57, 1), NoteEvent(6, 60, 1), NoteEvent(6, 64, 1),
                NoteEvent(9, 55, 1), NoteEvent(9, 59, 1), NoteEvent(9, 62, 1),
                NoteEvent(14, 57, 2), NoteEvent(14, 60, 2), NoteEvent(14, 64, 2)
            )
        ),
        LoopPreset(
            id = "gtr_spanish_arp",
            name = "Spanish Acoustic",
            subtitle = "Испанский фригийский перебор",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(0, 40, 2), NoteEvent(2, 47, 2), NoteEvent(4, 52, 2), NoteEvent(6, 53, 2),
                NoteEvent(8, 56, 2), NoteEvent(10, 53, 2), NoteEvent(12, 52, 2), NoteEvent(14, 47, 2)
            )
        ),
        LoopPreset(
            id = "gtr_blues_lick",
            name = "Blues Pentatonic",
            subtitle = "Блюзовая фраза в Ля-миноре",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(0, 57, 2), NoteEvent(2, 60, 2), NoteEvent(4, 62, 1),
                NoteEvent(5, 63, 1), NoteEvent(6, 64, 3), NoteEvent(10, 60, 2),
                NoteEvent(12, 57, 4)
            )
        ),
        LoopPreset(
            id = "gtr_metal_palm",
            name = "Heavy Metal Chug",
            subtitle = "Плотный драйв на 6-й струне",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(0, 40, 2), NoteEvent(0, 47, 2),
                NoteEvent(2, 40, 1), NoteEvent(3, 40, 1),
                NoteEvent(4, 43, 2), NoteEvent(4, 50, 2),
                NoteEvent(6, 40, 1), NoteEvent(7, 40, 1),
                NoteEvent(8, 45, 2), NoteEvent(8, 52, 2),
                NoteEvent(10, 43, 2), NoteEvent(12, 41, 4), NoteEvent(12, 48, 4)
            )
        ),
        LoopPreset(
            id = "gtr_strum_pop",
            name = "Pop Acoustic Strum",
            subtitle = "Аккордовый бой Am–C",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(0, 45, 4), NoteEvent(0, 52, 4), NoteEvent(0, 57, 4), NoteEvent(0, 60, 4),
                NoteEvent(6, 45, 2), NoteEvent(6, 52, 2), NoteEvent(6, 60, 2),
                NoteEvent(8, 48, 4), NoteEvent(8, 52, 4), NoteEvent(8, 55, 4), NoteEvent(8, 60, 4),
                NoteEvent(14, 48, 2), NoteEvent(14, 55, 2), NoteEvent(14, 60, 2)
            )
        ),
        LoopPreset(
            id = "gtr_indie_jangle",
            name = "Indie Clean Riff",
            subtitle = "Мелодичный инди-перебор",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(0, 64, 2), NoteEvent(2, 60, 2), NoteEvent(4, 64, 2), NoteEvent(6, 67, 2),
                NoteEvent(8, 69, 2), NoteEvent(10, 67, 2), NoteEvent(12, 64, 2), NoteEvent(14, 62, 2)
            )
        ),
        LoopPreset(
            id = "gtr_solo_sustain",
            name = "Singing Lead Solo",
            subtitle = "Протяжная соло-фраза",
            recommendedCategory = TimbreCategory.GUITARS,
            notes = listOf(
                NoteEvent(0, 64, 4), NoteEvent(4, 67, 2),
                NoteEvent(6, 69, 6), NoteEvent(12, 67, 2), NoteEvent(14, 64, 2)
            )
        )
    )

    private val brassStringsLoops = listOf(
        LoopPreset(
            id = "orch_strings_cinematic",
            name = "Cinematic Strings",
            subtitle = "Плавные протяжные струнные",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 57, 8), NoteEvent(0, 64, 8), NoteEvent(0, 69, 8),
                NoteEvent(8, 53, 8), NoteEvent(8, 60, 8), NoteEvent(8, 67, 8)
            )
        ),
        LoopPreset(
            id = "orch_brass_fanfare",
            name = "Brass Hit & Swell",
            subtitle = "Духовая секция с акцентами",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 57, 2), NoteEvent(0, 60, 2), NoteEvent(0, 64, 2),
                NoteEvent(3, 57, 1), NoteEvent(3, 60, 1), NoteEvent(3, 64, 1),
                NoteEvent(6, 55, 2), NoteEvent(6, 59, 2), NoteEvent(6, 62, 2),
                NoteEvent(10, 57, 6), NoteEvent(10, 60, 6), NoteEvent(10, 64, 6)
            )
        ),
        LoopPreset(
            id = "orch_trumpet_solo",
            name = "Jazz Trumpet Line",
            subtitle = "Выразительная мелодия трубы",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 69, 4), NoteEvent(4, 72, 2),
                NoteEvent(6, 74, 4), NoteEvent(10, 76, 4), NoteEvent(14, 72, 2)
            )
        ),
        LoopPreset(
            id = "orch_sax_smooth",
            name = "Smooth Sax Melody",
            subtitle = "Тёплая саксофонная фраза",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 64, 3), NoteEvent(3, 67, 3),
                NoteEvent(6, 69, 4), NoteEvent(10, 67, 2), NoteEvent(12, 64, 4)
            )
        ),
        LoopPreset(
            id = "orch_flute_air",
            name = "Airy Flute Motif",
            subtitle = "Лёгкая парящая флейта",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 76, 4), NoteEvent(4, 79, 2), NoteEvent(6, 81, 2),
                NoteEvent(8, 79, 4), NoteEvent(12, 76, 2), NoteEvent(14, 74, 2)
            )
        ),
        LoopPreset(
            id = "orch_cello_drama",
            name = "Dramatic Cello",
            subtitle = "Глубокая виолончельная линия",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 45, 6), NoteEvent(6, 48, 4),
                NoteEvent(10, 47, 2), NoteEvent(12, 43, 4)
            )
        ),
        LoopPreset(
            id = "orch_pizzicato_bounce",
            name = "Pizzicato Playful",
            subtitle = "Лёгкий щипковый оркестровый ритм",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 57, 1), NoteEvent(2, 60, 1), NoteEvent(4, 64, 1), NoteEvent(6, 60, 1),
                NoteEvent(8, 69, 1), NoteEvent(10, 67, 1), NoteEvent(12, 64, 1), NoteEvent(14, 60, 1)
            )
        ),
        LoopPreset(
            id = "orch_epic_chord",
            name = "Epic Full Sustain",
            subtitle = "Широкий аккорд на весь такт",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 45, 16), NoteEvent(0, 57, 16), NoteEvent(0, 64, 16), NoteEvent(0, 72, 16)
            )
        ),
        LoopPreset(
            id = "orch_staccato_ostinato",
            name = "Action Ostinato",
            subtitle = "Напряжённое струнное остинато",
            recommendedCategory = TimbreCategory.BRASS_STRINGS,
            notes = listOf(
                NoteEvent(0, 57, 2), NoteEvent(2, 57, 2), NoteEvent(4, 60, 2), NoteEvent(6, 57, 2),
                NoteEvent(8, 64, 2), NoteEvent(10, 62, 2), NoteEvent(12, 60, 2), NoteEvent(14, 59, 2)
            )
        )
    )

    private val retroLoops = listOf(
        LoopPreset(
            id = "retro_hero_arp",
            name = "8-Bit Hero Theme",
            subtitle = "Аркадная мелодия NES",
            recommendedCategory = TimbreCategory.RETRO,
            notes = listOf(
                NoteEvent(0, 69, 2), NoteEvent(2, 72, 2), NoteEvent(4, 76, 2), NoteEvent(6, 72, 2),
                NoteEvent(8, 79, 2), NoteEvent(10, 76, 2), NoteEvent(12, 74, 2), NoteEvent(14, 72, 2)
            )
        ),
        LoopPreset(
            id = "retro_fast_arp",
            name = "Chiptune Fast Arp",
            subtitle = "Молниеносный 16-шаговый аккорд",
            recommendedCategory = TimbreCategory.RETRO,
            notes = listOf(
                NoteEvent(0, 57, 1), NoteEvent(1, 60, 1), NoteEvent(2, 64, 1), NoteEvent(3, 69, 1),
                NoteEvent(4, 57, 1), NoteEvent(5, 60, 1), NoteEvent(6, 64, 1), NoteEvent(7, 69, 1),
                NoteEvent(8, 53, 1), NoteEvent(9, 57, 1), NoteEvent(10, 60, 1), NoteEvent(11, 65, 1),
                NoteEvent(12, 55, 1), NoteEvent(13, 59, 1), NoteEvent(14, 62, 1), NoteEvent(15, 67, 1)
            )
        ),
        LoopPreset(
            id = "retro_nes_bass",
            name = "NES Running Bass",
            subtitle = "Бодрый 8-битный треугольный бас",
            recommendedCategory = TimbreCategory.RETRO,
            notes = listOf(
                NoteEvent(0, 33, 2), NoteEvent(2, 45, 2), NoteEvent(4, 40, 2), NoteEvent(6, 45, 2),
                NoteEvent(8, 36, 2), NoteEvent(10, 48, 2), NoteEvent(12, 38, 2), NoteEvent(14, 43, 2)
            )
        ),
        LoopPreset(
            id = "retro_boss_battle",
            name = "Boss Battle Riff",
            subtitle = "Динамичный ретро-экшен",
            recommendedCategory = TimbreCategory.RETRO,
            notes = listOf(
                NoteEvent(0, 64, 2), NoteEvent(2, 65, 2), NoteEvent(4, 64, 2), NoteEvent(6, 62, 2),
                NoteEvent(8, 60, 2), NoteEvent(10, 62, 2), NoteEvent(12, 64, 4)
            )
        ),
        LoopPreset(
            id = "retro_coin_fx",
            name = "Arcade SFX Coins",
            subtitle = "Игровые ретро-эффекты",
            recommendedCategory = TimbreCategory.RETRO,
            notes = listOf(
                NoteEvent(0, 71, 1), NoteEvent(1, 76, 2),
                NoteEvent(6, 64, 1), NoteEvent(8, 72, 1), NoteEvent(9, 79, 2),
                NoteEvent(14, 69, 2)
            )
        ),
        LoopPreset(
            id = "retro_gameboy_melody",
            name = "GameBoy Adventure",
            subtitle = "Ностальгический 8-bit мотив",
            recommendedCategory = TimbreCategory.RETRO,
            notes = listOf(
                NoteEvent(0, 72, 3), NoteEvent(3, 71, 1), NoteEvent(4, 69, 2), NoteEvent(6, 67, 2),
                NoteEvent(8, 69, 4), NoteEvent(12, 64, 4)
            )
        ),
        LoopPreset(
            id = "retro_laser_pulse",
            name = "Space Laser Pulse",
            subtitle = "Космический 8-bit импульс",
            recommendedCategory = TimbreCategory.RETRO,
            notes = listOf(
                NoteEvent(0, 69, 1), NoteEvent(4, 72, 1), NoteEvent(7, 76, 1),
                NoteEvent(8, 79, 2), NoteEvent(12, 74, 1), NoteEvent(14, 72, 2)
            )
        ),
        LoopPreset(
            id = "retro_dungeon",
            name = "8-Bit Dungeon Pad",
            subtitle = "Мрачная ретро-гармония",
            recommendedCategory = TimbreCategory.RETRO,
            notes = listOf(
                NoteEvent(0, 57, 4), NoteEvent(4, 60, 4), NoteEvent(8, 63, 4), NoteEvent(12, 64, 4)
            )
        )
    )

    val allLoops: List<LoopPreset> =
        drumLoops + keysLoops + guitarLoops + bassLoops + brassStringsLoops + retroLoops

    fun loopsForCategory(category: TimbreCategory): List<LoopPreset> {
        return when (category) {
            TimbreCategory.DRUMS -> drumLoops
            TimbreCategory.BASS -> bassLoops
            TimbreCategory.KEYS -> keysLoops
            TimbreCategory.GUITARS -> guitarLoops
            TimbreCategory.BRASS_STRINGS -> brassStringsLoops
            TimbreCategory.RETRO -> retroLoops
        }
    }

    fun createDefaultEmptyTracks(): List<TrackState> = listOf(
        TrackState(id = 1, name = "Дорожка 1", timbre = TimbreId.ELECTRONIC_808_KIT, volume = 0.90f),
        TrackState(id = 2, name = "Дорожка 2", timbre = TimbreId.ACID_SYNTH_BASS, volume = 0.85f),
        TrackState(id = 3, name = "Дорожка 3", timbre = TimbreId.ELECTRIC_PIANO, volume = 0.80f),
        TrackState(id = 4, name = "Дорожка 4", timbre = TimbreId.CLEAN_ELECTRIC_GUITAR, volume = 0.80f)
    )

    fun createDemoTracks(): List<TrackState> {
        val houseBeat = drumLoops.first { it.id == "drum_house" }.toBarPattern()
        val rockBeat = drumLoops.first { it.id == "drum_rock_basic" }.toBarPattern()
        val drumFill = drumLoops.first { it.id == "drum_fill" }.toBarPattern()
        val bassOctave = bassLoops.first { it.id == "bass_octave" }.toBarPattern()
        val bassAcid = bassLoops.first { it.id == "bass_acid" }.toBarPattern()
        val keysChords = keysLoops.first { it.id == "keys_am_chords" }.toBarPattern()
        val keysStabs = keysLoops.first { it.id == "keys_house_stabs" }.toBarPattern()
        val gtrRiff = guitarLoops.first { it.id == "gtr_indie_jangle" }.toBarPattern()
        val leadHook = keysLoops.first { it.id == "keys_melody_hook" }.toBarPattern()

        return listOf(
            TrackState(
                id = 1,
                name = "Дорожка 1",
                timbre = TimbreId.ELECTRONIC_808_KIT,
                volume = 0.92f,
                bars = mapOf(
                    0 to houseBeat, 1 to houseBeat, 2 to houseBeat, 3 to drumFill,
                    4 to rockBeat, 5 to rockBeat, 6 to houseBeat, 7 to drumFill
                )
            ),
            TrackState(
                id = 2,
                name = "Дорожка 2",
                timbre = TimbreId.ACID_SYNTH_BASS,
                volume = 0.84f,
                bars = mapOf(
                    0 to bassOctave, 1 to bassOctave, 2 to bassAcid, 3 to bassAcid,
                    4 to bassOctave, 5 to bassAcid, 6 to bassOctave, 7 to bassAcid
                )
            ),
            TrackState(
                id = 3,
                name = "Дорожка 3",
                timbre = TimbreId.ELECTRIC_PIANO,
                volume = 0.78f,
                bars = mapOf(
                    0 to keysChords, 1 to keysChords, 2 to keysStabs, 3 to keysStabs,
                    4 to keysChords, 5 to keysStabs, 6 to keysChords, 7 to keysStabs
                )
            ),
            TrackState(
                id = 4,
                name = "Дорожка 4",
                timbre = TimbreId.OVERDRIVE_GUITAR,
                volume = 0.72f,
                bars = mapOf(
                    2 to gtrRiff, 3 to gtrRiff,
                    6 to gtrRiff, 7 to gtrRiff
                )
            ),
            TrackState(
                id = 5,
                name = "Дорожка 5",
                timbre = TimbreId.TRUMPET,
                volume = 0.76f,
                bars = mapOf(
                    4 to leadHook, 5 to leadHook, 6 to leadHook, 7 to leadHook
                )
            )
        )
    }
}
