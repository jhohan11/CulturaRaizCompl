package com.culturaraiz.mobile.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.culturaraiz.core.model.ContentCategory
import com.culturaraiz.mobile.presentation.MobileUiState
import com.culturaraiz.mobile.ui.components.ConnectionCard

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    uiState: MobileUiState,
    onExplore: () -> Unit,
    onCreate: () -> Unit,
    onOpenContent: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "CulturaRaíz",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Patrimonio cultural en pantalla",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Descubre, organiza y comparte contenido cultural con una Smart TV.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            ConnectionCard(tvConnected = uiState.tvConnected)
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onExplore,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Explorar")
                }
                Button(
                    onClick = onCreate,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Crear")
                }
            }
        }

        item {
            Text(
                text = "Categorías destacadas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(end = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    listOf(
                        ContentCategory.HANDICRAFT,
                        ContentCategory.GASTRONOMY,
                        ContentCategory.FESTIVITY,
                        ContentCategory.MUSIC
                    )
                ) { category ->
                    Card(
                        modifier = Modifier.heightIn(min = 40.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = category.displayName,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Contenido reciente",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(uiState.contents.take(3), key = { it.id }) { content ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenContent(content.id) },
                shape = RoundedCornerShape(20.dp)
            ) {
                Column {
                    AsyncImage(
                        model = content.imageUrl,
                        contentDescription = content.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            content.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            content.category.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
