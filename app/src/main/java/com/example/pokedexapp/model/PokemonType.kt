package com.example.pokedexapp.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.pokedexapp.R

enum class PokemonType(
    val apiName: String,
    val displayName: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    @DrawableRes val iconRes: Int
) {
    GRASS("grass", "Grass", Color(0xFF74CB48), Color(0xFFA7DB8D), R.drawable.type_grass),
    POISON("poison", "Poison", Color(0xFFA43E9E), Color(0xFFC183C1), R.drawable.type_poison),
    FIRE("fire", "Fire", Color(0xFFF57D31), Color(0xFFF5AC78), R.drawable.type_fire),
    WATER("water", "Water", Color(0xFF6493EB), Color(0xFF9DB7F5), R.drawable.type_water),
    BUG("bug", "Bug", Color(0xFFA7B723), Color(0xFFC6D16E), R.drawable.type_bug),
    NORMAL("normal", "Normal", Color(0xFFAAA67F), Color(0xFFC6C6A7), R.drawable.type_normal),
    ELECTRIC("electric", "Electric", Color(0xFFF9CF30), Color(0xFFFAE078), R.drawable.type_electric),
    GROUND("ground", "Ground", Color(0xFFD29463), Color(0xFFDC7545), R.drawable.type_ground),
    FAIRY("fairy", "Fairy", Color(0xFFE69EAC), Color(0xFFF4BDC9), R.drawable.type_fairy),
    FIGHTING("fighting", "Fighting", Color(0xFFC12239), Color(0xFFD67873), R.drawable.type_fighting),
    PSYCHIC("psychic", "Psychic", Color(0xFFFB5584), Color(0xFFFA92B2), R.drawable.type_psychic),
    ROCK("rock", "Rock", Color(0xFFB69E31), Color(0xFFD1C17D), R.drawable.type_rock),
    STEEL("steel", "Steel", Color(0xFFB7B9D0), Color(0xFFD1D1E0), R.drawable.type_steel),
    ICE("ice", "Ice", Color(0xFF9AD6DF), Color(0xFFBCE6E6), R.drawable.type_ice),
    GHOST("ghost", "Ghost", Color(0xFF70559B), Color(0xFFA292BC), R.drawable.type_ghost),
    DRAGON("dragon", "Dragon", Color(0xFF7037FF), Color(0xFFA27DFA), R.drawable.type_dragon),
    DARK("dark", "Dark", Color(0xFF75574C), Color(0xFFA29288), R.drawable.type_dark),
    FLYING("flying", "Flying", Color(0xFFA891EC), Color(0xFFC6B7F5), R.drawable.type_flying);

    companion object {
        fun fromApiName(name: String): PokemonType {
            return entries.find { it.apiName.equals(name, ignoreCase = true) } ?: NORMAL
        }
    }
}