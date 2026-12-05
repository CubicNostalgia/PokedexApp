package com.example.pokedexapp.model

import androidx.compose.ui.graphics.Color

enum class RegionDex(
    val id: String,
    val title: String,
    val subtitle: String,
    val pokedexSlugs: List<String>,
    val accentColor: Color
) {
    NATIONAL("national", "National Dex", "Todos os 1.025 Pokémon registrados", emptyList(), Color(0xFFDC0A2D)),
    KANTO("kanto", "Kanto", "Gen I • #001 – #151", listOf("kanto"), Color(0xFFE53935)),
    JOHTO("johto", "Johto", "Gen II • #152 – #251", listOf("original-johto"), Color(0xFFFFB300)),
    HOENN("hoenn", "Hoenn", "Gen III • #252 – #386", listOf("hoenn"), Color(0xFF1E88E5)),
    SINNOH("sinnoh", "Sinnoh", "Gen IV • #387 – #493", listOf("extended-sinnoh"), Color(0xFF5E35B1)),
    UNOVA("unova", "Unova", "Gen V • #494 – #649", listOf("updated-unova"), Color(0xFF3949AB)),
    KALOS("kalos", "Kalos", "Gen VI • #650 – #721", listOf("kalos-central", "kalos-coastal", "kalos-mountain"), Color(0xFFD81B60)),
    ALOLA("alola", "Alola", "Gen VII • #722 – #809", listOf("updated-alola"), Color(0xFFFB8C00)),
    GALAR("galar", "Galar", "Gen VIII • #810 – #905", listOf("galar"), Color(0xFF8E24AA)),
    PALDEA("paldea", "Paldea", "Gen IX • #906 – #1025", listOf("paldea"), Color(0xFF43A047));

    companion object {
        fun fromId(id: String): RegionDex = entries.find { it.id == id } ?: NATIONAL
        fun regionalList(): List<RegionDex> = entries.filter { it != NATIONAL }
    }
}