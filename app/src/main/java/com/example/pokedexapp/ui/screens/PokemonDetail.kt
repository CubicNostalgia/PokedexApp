package com.example.pokedexapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pokedexapp.ui.components.TypeBadgeChip
import com.example.pokedexapp.viewmodel.PokedexViewModel
import java.util.Locale

@Composable
fun PokemonDetailScreen(
    pokemonId: Int,
    viewModel: PokedexViewModel,
    onBack: () -> Unit
) {
    val detail by viewModel.selectedDetail.collectAsState()
    val isLoading by viewModel.isDetailLoading.collectAsState()

    LaunchedEffect(pokemonId) {
        viewModel.loadPokemonDetail(pokemonId)
    }

    if (isLoading || detail == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFFDC0A2D))
        }
        return
    }

    val pokemon = detail!!
    val themeColor = pokemon.primaryType.primaryColor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeColor)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Barra superior: Botão voltar + Nome + #ID
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White
                    )
                }
                Text(
                    text = pokemon.displayName,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = pokemon.formattedId,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        // Sobreposição da imagem oficial entre o fundo colorido e o card branco
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 135.dp)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 68.dp, start = 20.dp, end = 20.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Badges dos tipos com ícones do Pokémon GO
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pokemon.types.forEach { type ->
                            TypeBadgeChip(type = type)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Seção About
                    Text(
                        text = "About",
                        color = themeColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AboutColumn(
                            value = String.format(Locale("pt", "BR"), "%.1f kg", pokemon.weightKg),
                            label = "Weight"
                        )
                        VerticalDivider(modifier = Modifier.height(44.dp), color = Color(0xFFE0E0E0))
                        AboutColumn(
                            value = String.format(Locale("pt", "BR"), "%.1f m", pokemon.heightM),
                            label = "Height"
                        )
                        VerticalDivider(modifier = Modifier.height(44.dp), color = Color(0xFFE0E0E0))
                        AboutColumn(
                            value = pokemon.abilities.joinToString("\n"),
                            label = "Abilities"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = pokemon.description,
                        fontSize = 13.sp,
                        color = Color(0xFF424242),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Seção Base Stats
                    Text(
                        text = "Base Stats",
                        color = themeColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        pokemon.stats.forEach { stat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stat.label,
                                    color = themeColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(44.dp)
                                )
                                Text(
                                    text = stat.formattedValue,
                                    color = Color(0xFF212121),
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(36.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { (stat.value / 255f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = themeColor,
                                    trackColor = themeColor.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }
            }

            // Artwork oficial centralizada no topo
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.displayName,
                modifier = Modifier.size(195.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun AboutColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF212121),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF757575)
        )
    }
}