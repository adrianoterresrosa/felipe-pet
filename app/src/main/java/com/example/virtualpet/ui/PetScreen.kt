package com.example.virtualpet.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.virtualpet.viewmodel.PetViewModel

@Composable
fun PetScreen(viewModel: PetViewModel = viewModel()) {
    val petState by viewModel.petState.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Nome: ${petState.petName}", style = MaterialTheme.typography.titleLarge)
        Text(text = "Idade: ${petState.petAge} dias")
        Text(text = "Nível: ${petState.level} | Moedas: ${petState.coins}")
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(text = "Fome: ${petState.hunger}/100")
        Text(text = "Energia: ${petState.energy}/100")
        Text(text = "Higiene: ${petState.hygiene}/100")
        Text(text = "Felicidade: ${petState.happiness}/100")

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.feedPet() }) { Text("Alimentar") }
            Button(onClick = { viewModel.playWithPet() }) { Text("Brincar") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.cleanPet() }) { Text("Dar Banho") }
            Button(onClick = { viewModel.sleepPet() }) { Text("Dormir") }
        }
    }
}
