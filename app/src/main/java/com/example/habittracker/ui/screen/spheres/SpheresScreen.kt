package com.example.habittracker.ui.screen.spheres

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.habittracker.R
import com.example.habittracker.domain.model.SphereEntity
import androidx.core.graphics.toColorInt
import com.example.habittracker.domain.utils.XpCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpheresScreen(
    viewModel: SpheresViewModel,
    onNavigationAdd : () -> Unit,
    onSphereClick: (Long) -> Unit
) {
    val spheres by viewModel.spheres.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.SpheresScreen_Header))
                        },
                actions = {
                    IconButton(onClick = onNavigationAdd) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить сферу")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(5.dp)) }
            item { UserStats() }
            item { Spacer(modifier = Modifier.height(8.dp)) }

            if (spheres.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.SpheresNone_Text),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else  {
                items(spheres, key = { it.id }) { sphere ->
                    SphereCard(
                        sphere = sphere,
                        onSphereClick = { onSphereClick(sphere.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun SphereCard(
    sphere: SphereEntity,
    onSphereClick: () -> (Unit)
) {
    val barColor = Color(sphere.colorHex.toColorInt())

    val requiredXp = XpCalculator.getXpForNextLevel(sphere.level)
    val progress = (sphere.currentXp.toFloat() / requiredXp).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = onSphereClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sphere.name,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.SphereLevel_Text) +  " ${sphere.level}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "${sphere.currentXp}/${XpCalculator.getXpForNextLevel(sphere.level)} Xp",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(5.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
fun UserStats() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(stringResource(R.string.UserProgress_Header), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(stringResource(R.string.ActiveDaysStat_Text), style = MaterialTheme.typography.bodySmall)
                    Text(
                        "24",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(stringResource(R.string.XPCountStat_Text), style = MaterialTheme.typography.bodySmall)
                    Text(
                        "450",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(stringResource(R.string.StreakStat_Text), style = MaterialTheme.typography.bodySmall)
                    Text(
                        "5 дней",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
