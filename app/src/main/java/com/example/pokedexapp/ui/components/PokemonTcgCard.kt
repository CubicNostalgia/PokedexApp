package com.example.pokedexapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pokedexapp.model.PokemonSummary
import com.example.pokedexapp.model.PokemonType

@Composable
fun PokemonTcgCard(
    pokemon: PokemonSummary,
    isGrid: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = pokemon.primaryType
    val secondary = pokemon.types.getOrNull(1) ?: primary

    val cardBrush = Brush.linearGradient(
        colors = listOf(
            primary.primaryColor,
            secondary.secondaryColor
        )
    )

    // Borda estilo carta TCG (amarelo/dourado clássico)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(3.dp, Color(0xFFFFD54F)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        if (isGrid) {
            TcgGridContent(pokemon = pokemon, cardBrush = cardBrush)
        } else {
            TcgListContent(pokemon = pokemon, cardBrush = cardBrush)
        }
    }
}

@Composable
private fun TcgGridContent(
    pokemon: PokemonSummary,
    cardBrush: Brush
) {
    Column(
        modifier = Modifier
            .background(cardBrush)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabeçalho da carta TCG: #ID + Ícones dos Tipos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pokemon.formattedId,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                pokemon.types.forEach { type ->
                    TypeIconCircle(type = type, size = 18)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Janela da ilustração estilo carta TCG
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.15f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.displayName,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Faixa inferior com o nome do Pokémon
        Surface(
            color = Color.Black.copy(alpha = 0.25f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = pokemon.displayName,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun TcgListContent(
    pokemon: PokemonSummary,
    cardBrush: Brush
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardBrush)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pokemon.formattedId,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = pokemon.displayName,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                pokemon.types.forEach { type ->
                    TypeBadgeChip(type = type)
                }
            }
        }

        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.displayName,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun TypeIconCircle(type: PokemonType, size: Int = 20) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(type.primaryColor),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = type.iconRes),
            contentDescription = type.displayName,
            modifier = Modifier.size((size * 0.72f).dp)
        )
    }
}

@Composable
fun TypeBadgeChip(type: PokemonType) {
    Surface(
        color = Color.Black.copy(alpha = 0.28f),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(id = type.iconRes),
                contentDescription = type.displayName,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = type.displayName,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}