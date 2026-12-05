package com.example.pokedexapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pokedexapp.model.RegionDex
import com.example.pokedexapp.ui.screens.DexListScreen
import com.example.pokedexapp.ui.screens.HomeScreen
import com.example.pokedexapp.ui.screens.PokemonDetailScreen
import com.example.pokedexapp.viewmodel.PokedexViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val pokedexViewModel: PokedexViewModel = viewModel()

            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                composable("home") {
                    HomeScreen(
                        viewModel = pokedexViewModel,
                        onSelectRegion = { region ->
                            navController.navigate("dex/${region.id}")
                        },
                        onSelectPokemon = { pokemonId ->
                            navController.navigate("detail/$pokemonId")
                        }
                    )
                }

                composable(
                    route = "dex/{regionId}",
                    arguments = listOf(navArgument("regionId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val regionId = backStackEntry.arguments?.getString("regionId") ?: "national"
                    DexListScreen(
                        region = RegionDex.fromId(regionId),
                        viewModel = pokedexViewModel,
                        onBack = { navController.popBackStack() },
                        onSelectPokemon = { pokemonId ->
                            navController.navigate("detail/$pokemonId")
                        }
                    )
                }

                composable(
                    route = "detail/{pokemonId}",
                    arguments = listOf(navArgument("pokemonId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val pokemonId = backStackEntry.arguments?.getInt("pokemonId") ?: 1
                    PokemonDetailScreen(
                        pokemonId = pokemonId,
                        viewModel = pokedexViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}