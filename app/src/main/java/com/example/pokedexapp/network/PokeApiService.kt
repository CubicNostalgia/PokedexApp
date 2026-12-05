package com.example.pokedexapp.network

import com.example.pokedexapp.model.PokedexRegionResponse
import com.example.pokedexapp.model.PokemonDetailResponse
import com.example.pokedexapp.model.PokemonListResponse
import com.example.pokedexapp.model.PokemonSpeciesResponse
import com.example.pokedexapp.model.TypeDetailResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokeApiService {

    @GET("pokemon")
    suspend fun getAllPokemon(
        @Query("limit") limit: Int = 1025,
        @Query("offset") offset: Int = 0
    ): PokemonListResponse

    @GET("type/{id}")
    suspend fun getTypeDetail(@Path("id") typeId: Int): TypeDetailResponse

    @GET("pokedex/{slug}")
    suspend fun getRegionalPokedex(@Path("slug") slug: String): PokedexRegionResponse

    @GET("pokemon/{id}")
    suspend fun getPokemonDetail(@Path("id") id: Int): PokemonDetailResponse

    @GET("pokemon-species/{id}")
    suspend fun getPokemonSpecies(@Path("id") id: Int): PokemonSpeciesResponse

    companion object {
        private const val BASE_URL = "https://pokeapi.co/api/v2/"

        val instance: PokeApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PokeApiService::class.java)
        }
    }
}