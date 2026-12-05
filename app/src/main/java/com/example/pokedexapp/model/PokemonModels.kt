package com.example.pokedexapp.model

import com.google.gson.annotations.SerializedName

// --- Modelos de Domínio para a UI ---
data class PokemonSummary(
    val id: Int,
    val name: String,
    val types: List<PokemonType>
) {
    val formattedId: String
        get() = "#${id.toString().padStart(3, '0')}"

    val displayName: String
        get() = name.replaceFirstChar { it.uppercase() }
            .replace("-", " ")

    val imageUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

    val primaryType: PokemonType
        get() = types.firstOrNull() ?: PokemonType.NORMAL
}

data class PokemonStat(
    val label: String,
    val value: Int
) {
    val formattedValue: String
        get() = value.toString().padStart(3, '0')
}

data class PokemonDetail(
    val id: Int,
    val name: String,
    val types: List<PokemonType>,
    val weightKg: Float,
    val heightM: Float,
    val abilities: List<String>,
    val description: String,
    val stats: List<PokemonStat>
) {
    val formattedId: String
        get() = "#${id.toString().padStart(3, '0')}"

    val displayName: String
        get() = name.replaceFirstChar { it.uppercase() }.replace("-", " ")

    val imageUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

    val primaryType: PokemonType
        get() = types.firstOrNull() ?: PokemonType.NORMAL
}

// --- DTOs da PokéAPI ---
data class NamedApiResource(
    val name: String,
    val url: String
) {
    fun extractId(): Int = url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: -1
}

data class PokemonListResponse(
    val results: List<NamedApiResource>
)

data class TypeDetailResponse(
    val name: String,
    val pokemon: List<TypePokemonSlot>
)

data class TypePokemonSlot(
    val slot: Int,
    val pokemon: NamedApiResource
)

data class PokedexRegionResponse(
    @SerializedName("pokemon_entries") val pokemonEntries: List<PokedexEntryDto>
)

data class PokedexEntryDto(
    @SerializedName("entry_number") val entryNumber: Int,
    @SerializedName("pokemon_species") val pokemonSpecies: NamedApiResource
)

data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<PokemonTypeSlotDto>,
    val abilities: List<PokemonAbilitySlotDto>,
    val stats: List<PokemonStatSlotDto>
)

data class PokemonTypeSlotDto(
    val slot: Int,
    val type: NamedApiResource
)

data class PokemonAbilitySlotDto(
    val ability: NamedApiResource
)

data class PokemonStatSlotDto(
    @SerializedName("base_stat") val baseStat: Int,
    val stat: NamedApiResource
)

data class PokemonSpeciesResponse(
    @SerializedName("flavor_text_entries") val flavorTextEntries: List<FlavorTextEntryDto>
)

data class FlavorTextEntryDto(
    @SerializedName("flavor_text") val flavorText: String,
    val language: NamedApiResource
)