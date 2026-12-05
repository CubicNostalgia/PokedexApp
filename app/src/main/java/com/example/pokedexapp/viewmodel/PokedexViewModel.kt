package com.example.pokedexapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedexapp.model.PokemonDetail
import com.example.pokedexapp.model.PokemonSummary
import com.example.pokedexapp.model.RegionDex
import com.example.pokedexapp.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PokedexViewModel(
    private val repository: PokemonRepository = PokemonRepository()
) : ViewModel() {

    private val _nationalPokemon = MutableStateFlow<List<PokemonSummary>>(emptyList())
    val nationalPokemon: StateFlow<List<PokemonSummary>> = _nationalPokemon.asStateFlow()

    private val _activeDexPokemon = MutableStateFlow<List<PokemonSummary>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isGridMode = MutableStateFlow(true)
    val isGridMode: StateFlow<Boolean> = _isGridMode.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _selectedDetail = MutableStateFlow<PokemonDetail?>(null)
    val selectedDetail: StateFlow<PokemonDetail?> = _selectedDetail.asStateFlow()

    private val _isDetailLoading = MutableStateFlow(false)
    val isDetailLoading: StateFlow<Boolean> = _isDetailLoading.asStateFlow()

    // Resultados filtrados na HomeScreen (busca global na National Dex)
    val homeSearchResults: StateFlow<List<PokemonSummary>> =
        combine(_nationalPokemon, _searchQuery) { list, query ->
            filterPokemon(list, query)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Resultados filtrados na DexListScreen (National ou Regional)
    val filteredActiveDexPokemon: StateFlow<List<PokemonSummary>> =
        combine(_activeDexPokemon, _searchQuery) { list, query ->
            filterPokemon(list, query)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadNationalDex()
    }

    fun loadNationalDex() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            runCatching { repository.getNationalDex() }
                .onSuccess { _nationalPokemon.value = it }
                .onFailure { _errorMessage.value = "Erro ao conectar com a PokéAPI. Verifique sua internet." }
            _isLoading.value = false
        }
    }

    fun loadDexByRegion(region: RegionDex) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            runCatching { repository.getRegionalDex(region) }
                .onSuccess { _activeDexPokemon.value = it }
                .onFailure { _errorMessage.value = "Não foi possível carregar a Pokédex de ${region.title}." }
            _isLoading.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleViewMode() {
        _isGridMode.value = !_isGridMode.value
    }

    fun loadPokemonDetail(pokemonId: Int) {
        viewModelScope.launch {
            _isDetailLoading.value = true
            _selectedDetail.value = null
            runCatching { repository.getPokemonDetail(pokemonId) }
                .onSuccess { _selectedDetail.value = it }
            _isDetailLoading.value = false
        }
    }

    private fun filterPokemon(list: List<PokemonSummary>, rawQuery: String): List<PokemonSummary> {
        val query = rawQuery.trim()
        if (query.isEmpty()) return list

        val numericQuery = query.removePrefix("#").trimStart('0').toIntOrNull()
        return list.filter { pokemon ->
            val matchesName = pokemon.name.contains(query, ignoreCase = true) ||
                    pokemon.displayName.contains(query, ignoreCase = true)
            val matchesId = numericQuery != null && pokemon.id == numericQuery
            matchesName || matchesId
        }
    }
}