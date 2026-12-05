package com.example.pokedexapp.repository

import com.example.pokedexapp.model.PokemonDetail
import com.example.pokedexapp.model.PokemonStat
import com.example.pokedexapp.model.PokemonSummary
import com.example.pokedexapp.model.PokemonType
import com.example.pokedexapp.model.RegionDex
import com.example.pokedexapp.network.PokeApiService
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class PokemonRepository(
    private val api: PokeApiService = PokeApiService.instance
) {
    private var cachedNationalDex: List<PokemonSummary> = emptyList()
    private val cachedRegions = mutableMapOf<RegionDex, List<PokemonSummary>>()

    suspend fun getNationalDex(): List<PokemonSummary> = coroutineScope {
        if (cachedNationalDex.isNotEmpty()) return@coroutineScope cachedNationalDex

        val listDeferred = async { api.getAllPokemon(limit = 1025, offset = 0) }

        // Busca os 18 tipos em paralelo para colorir instantaneamente todas as cartas TCG
        val typesDeferred = (1..18).map { typeId ->
            async { runCatching { api.getTypeDetail(typeId) }.getOrNull() }
        }

        val rawList = listDeferred.await().results
        val typeResponses = typesDeferred.awaitAll().filterNotNull()

        val typesByPokemonId = mutableMapOf<Int, MutableList<Pair<Int, PokemonType>>>()
        for (typeResponse in typeResponses) {
            val enumType = PokemonType.fromApiName(typeResponse.name)
            for (slotEntry in typeResponse.pokemon) {
                val pId = slotEntry.pokemon.extractId()
                if (pId in 1..1025) {
                    typesByPokemonId.getOrPut(pId) { mutableListOf() }
                        .add(slotEntry.slot to enumType)
                }
            }
        }

        cachedNationalDex = rawList.mapNotNull { item ->
            val id = item.extractId()
            if (id !in 1..1025) return@mapNotNull null
            val sortedTypes = typesByPokemonId[id]
                ?.sortedBy { it.first }
                ?.map { it.second }
                ?.distinct()
                ?: listOf(PokemonType.NORMAL)
            PokemonSummary(id = id, name = item.name, types = sortedTypes)
        }

        cachedNationalDex
    }

    suspend fun getRegionalDex(region: RegionDex): List<PokemonSummary> = coroutineScope {
        if (region == RegionDex.NATIONAL) return@coroutineScope getNationalDex()
        cachedRegions[region]?.let { return@coroutineScope it }

        val nationalMap = getNationalDex().associateBy { it.id }

        val entries = region.pokedexSlugs.map { slug ->
            async { api.getRegionalPokedex(slug).pokemonEntries }
        }.awaitAll().flatten()

        val regionalList = entries
            .map { it.pokemonSpecies.extractId() }
            .distinct()
            .mapNotNull { nationalId -> nationalMap[nationalId] }

        cachedRegions[region] = regionalList
        regionalList
    }

    suspend fun getPokemonDetail(id: Int): PokemonDetail = coroutineScope {
        val detailDeferred = async { api.getPokemonDetail(id) }
        val speciesDeferred = async { runCatching { api.getPokemonSpecies(id) }.getOrNull() }

        val detail = detailDeferred.await()
        val species = speciesDeferred.await()

        val types = detail.types
            .sortedBy { it.slot }
            .map { PokemonType.fromApiName(it.type.name) }

        val abilities = detail.abilities.map { slot ->
            slot.ability.name.replaceFirstChar { it.uppercase() }.replace("-", " ")
        }

        val description = species?.flavorTextEntries
            ?.firstOrNull { it.language.name == "en" }
            ?.flavorText
            ?.replace("\n", " ")
            ?.replace("\u000c", " ")
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            ?: "Sem descrição disponível para este Pokémon."

        val statLabels = mapOf(
            "hp" to "HP",
            "attack" to "ATK",
            "defense" to "DEF",
            "special-attack" to "SATK",
            "special-defense" to "SDEF",
            "speed" to "SPD"
        )

        val stats = detail.stats.map { s ->
            PokemonStat(
                label = statLabels[s.stat.name] ?: s.stat.name.uppercase(),
                value = s.baseStat
            )
        }

        PokemonDetail(
            id = detail.id,
            name = detail.name,
            types = types,
            weightKg = detail.weight / 10f,
            heightM = detail.height / 10f,
            abilities = abilities,
            description = description,
            stats = stats
        )
    }
}