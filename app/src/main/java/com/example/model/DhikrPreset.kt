package com.example.model

data class DhikrPreset(
    val id: Int,
    val label: String,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val isCustom: Boolean = false,
)

object DhikrCatalog {
    val presets: List<DhikrPreset> = listOf(
        DhikrPreset(
            id = 0,
            label = "SubhanAllah (سُبْحَانَ اللَّهِ)",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "SubhanAllah",
            meaning = "Glory be to Allah",
        ),
        DhikrPreset(
            id = 1,
            label = "Alhamdulillah (الْحَمْدُ لِلَّهِ)",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            meaning = "All praise is due to Allah",
        ),
        DhikrPreset(
            id = 2,
            label = "Allahu Akbar (اللَّهُ أَكْبَرُ)",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            meaning = "Allah is the Greatest",
        ),
        DhikrPreset(
            id = 3,
            label = "Astaghfirullah (أَسْتَغْفِرُ اللَّهَ)",
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            transliteration = "Astaghfirullah",
            meaning = "I seek forgiveness from Allah",
        ),
        DhikrPreset(
            id = 4,
            label = "La ilaha illallah (لَا إِلَٰهَ إِلَّا اللَّهُ)",
            arabic = "لَا إِلَٰهَ إِلَّا اللَّهُ",
            transliteration = "La ilaha illallah",
            meaning = "There is no deity worthy of worship except Allah",
        ),
        DhikrPreset(
            id = 5,
            label = "Salawat (اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ)",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ",
            transliteration = "Allahumma salli 'ala Muhammad",
            meaning = "O Allah, send blessings upon Muhammad",
        ),
        DhikrPreset(
            id = 6,
            label = "Free Counter (Custom)",
            arabic = "ذِكْرُ اللَّهِ",
            transliteration = "Custom Dhikr",
            meaning = "Tap mindfully with your personal remembrance",
            isCustom = true,
        ),
    )

    val targetOptions: List<Int> = listOf(33, 99, 100, 1000, 0)
}
