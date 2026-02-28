package com.example.virtualpet.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.virtualpet.viewmodel.PetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: PetViewModel = viewModel()) {
    val petState by viewModel.petState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Show toast messages
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val buttonsEnabled = !petState.isActionCoolingDown && !petState.isSleeping

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = petState.petName, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { /* TODO: Edit Pet Name */ }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Name", modifier = Modifier.size(16.dp))
                            }
                            if (petState.isSick) {
                                Icon(Icons.Default.Warning, contentDescription = "Doente", tint = Color(0xFFFF5722), modifier = Modifier.size(20.dp))
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(text = "Lvl ${petState.level}", color = MaterialTheme.colorScheme.primary)
                            Text(text = "🪙 ${petState.coins}", color = Color(0xFFFFD700))
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // Central Area - Pet Placeholder
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1A1A2E),
                                Color(0xFF16213E),
                                Color(0xFF0F3460)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (petState.isSleeping) "😴" else if (petState.isSick) "🤒" else "🐱",
                        fontSize = 100.sp
                    )
                    if (petState.isSleeping) {
                        Text(
                            text = "Zzz...",
                            color = Color(0xFFBB86FC),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status Bars Area
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusBar(icon = Icons.Default.LocalDining, name = "Fome", value = petState.hunger)
                StatusBar(icon = Icons.Default.Bedtime, name = "Energia", value = petState.energy)
                StatusBar(icon = Icons.Default.Bathtub, name = "Higiene", value = petState.hygiene)
                StatusBar(icon = Icons.Default.Favorite, name = "Felicidade", value = petState.happiness)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cooldown indicator
            if (petState.isActionCoolingDown) {
                Text(
                    text = "⏳ Cooldown...",
                    color = Color(0xFFFFC107),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionButton(
                    icon = Icons.Default.LocalDining,
                    label = "Alimentar",
                    contentDescription = "Feed",
                    onClick = { viewModel.feedPet() },
                    color = Color(0xFFFF9800),
                    enabled = buttonsEnabled
                )
                ActionButton(
                    icon = Icons.Default.Bedtime,
                    label = "Dormir",
                    contentDescription = "Sleep",
                    onClick = { viewModel.sleepPet() },
                    color = Color(0xFF673AB7),
                    enabled = !petState.isActionCoolingDown
                )
                ActionButton(
                    icon = Icons.Default.Bathtub,
                    label = "Banho",
                    contentDescription = "Bath",
                    onClick = { viewModel.bathPet() },
                    color = Color(0xFF03A9F4),
                    enabled = buttonsEnabled
                )
                ActionButton(
                    icon = Icons.Default.PlayArrow,
                    label = "Brincar",
                    contentDescription = "Play",
                    onClick = { viewModel.playWithPet() },
                    color = Color(0xFFE91E63),
                    enabled = buttonsEnabled
                )
            }
        }
    }
}

@Composable
fun StatusBar(icon: ImageVector, name: String, value: Float) {
    val progressColor = when {
        value >= 70f -> Color(0xFF4CAF50)
        value >= 40f -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = name,
            tint = progressColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = (value / 100f).coerceIn(0f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${value.toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = progressColor,
            modifier = Modifier.width(44.dp)
        )
    }
}

@Composable
fun ActionButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    color: Color,
    enabled: Boolean = true
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = if (enabled) color else Color.Gray,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else Color.Gray
        )
    }
}
