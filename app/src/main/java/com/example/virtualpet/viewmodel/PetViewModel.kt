package com.example.virtualpet.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.virtualpet.model.PetState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PetViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "PetViewModel"
        private const val PREFS_NAME = "virtual_pet_prefs"
        private const val DECAY_INTERVAL_MS = 30_000L  // 30 segundos
        private const val COOLDOWN_MS = 3_000L         // 3 segundos
        private const val SLEEP_DURATION_MS = 5_000L   // 5 segundos
    }

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _petState = MutableStateFlow(PetState())
    val petState: StateFlow<PetState> = _petState.asStateFlow()

    // Feedback messages via StateFlow
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        loadGameState()
        startDecayLoop()
    }

    // =============================================
    // INTERACTIONS
    // =============================================

    fun feedPet() {
        val current = _petState.value
        if (current.isActionCoolingDown || current.isSleeping) {
            _toastMessage.value = if (current.isSleeping) "O pet está dormindo! 💤" else "Aguarde o cooldown..."
            return
        }
        if (current.coins < 10) {
            _toastMessage.value = "Moedas insuficientes! (precisa 10 🪙)"
            return
        }

        Log.d(TAG, "🍖 Alimentando o pet...")
        _petState.update {
            it.copy(
                hunger = (it.hunger + 30f).coerceAtMost(100f),
                happiness = (it.happiness + 5f).coerceAtMost(100f),
                coins = it.coins - 10
            )
        }
        _toastMessage.value = "Nhom nhom! 🍖 (-10 🪙)"
        startCooldown()
        saveGameState()
    }

    fun sleepPet() {
        val current = _petState.value
        if (current.isActionCoolingDown || current.isSleeping) {
            _toastMessage.value = if (current.isSleeping) "O pet já está dormindo! 💤" else "Aguarde o cooldown..."
            return
        }

        Log.d(TAG, "😴 Pet dormindo por 5 segundos...")
        _petState.update { it.copy(isSleeping = true) }
        _toastMessage.value = "Zzz... dormindo 💤"

        viewModelScope.launch {
            delay(SLEEP_DURATION_MS)
            _petState.update {
                it.copy(
                    energy = (it.energy + 50f).coerceAtMost(100f),
                    hunger = (it.hunger - 10f).coerceAtLeast(0f),
                    isSleeping = false
                )
            }
            _toastMessage.value = "Acordou cheio de energia! ⚡"
            saveGameState()
        }
    }

    fun bathPet() {
        val current = _petState.value
        if (current.isActionCoolingDown || current.isSleeping) {
            _toastMessage.value = if (current.isSleeping) "O pet está dormindo! 💤" else "Aguarde o cooldown..."
            return
        }
        if (current.coins < 5) {
            _toastMessage.value = "Moedas insuficientes! (precisa 5 🪙)"
            return
        }

        Log.d(TAG, "🛁 Dando banho no pet...")
        _petState.update {
            it.copy(
                hygiene = (it.hygiene + 40f).coerceAtMost(100f),
                happiness = (it.happiness + 10f).coerceAtMost(100f),
                coins = it.coins - 5
            )
        }
        _toastMessage.value = "Limpinho! 🛁 (-5 🪙)"
        startCooldown()
        saveGameState()
    }

    fun playWithPet() {
        val current = _petState.value
        if (current.isActionCoolingDown || current.isSleeping) {
            _toastMessage.value = if (current.isSleeping) "O pet está dormindo! 💤" else "Aguarde o cooldown..."
            return
        }

        Log.d(TAG, "🎮 Brincando com o pet...")
        _petState.update {
            it.copy(
                happiness = (it.happiness + 20f).coerceAtMost(100f),
                energy = (it.energy - 15f).coerceAtLeast(0f),
                coins = it.coins + 5
            )
        }
        _toastMessage.value = "Diversão! 🎮 (+5 🪙)"
        startCooldown()
        saveGameState()
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // =============================================
    // COOLDOWN
    // =============================================

    private fun startCooldown() {
        _petState.update { it.copy(isActionCoolingDown = true) }
        viewModelScope.launch {
            delay(COOLDOWN_MS)
            _petState.update { it.copy(isActionCoolingDown = false) }
        }
    }

    // =============================================
    // DECAY LOOP
    // =============================================

    private fun startDecayLoop() {
        viewModelScope.launch {
            while (true) {
                delay(DECAY_INTERVAL_MS)
                applyDecay(1)
                checkPetHealth()
                saveGameState()
            }
        }
    }

    private fun applyDecay(cycles: Int) {
        _petState.update { state ->
            var newHunger = (state.hunger - 5f * cycles).coerceAtLeast(0f)
            var newEnergy = (state.energy - 3f * cycles).coerceAtLeast(0f)
            var newHygiene = (state.hygiene - 2f * cycles).coerceAtLeast(0f)
            var newHappiness = (state.happiness - 4f * cycles).coerceAtLeast(0f)

            // Penalidade extra de felicidade por estado crítico
            val hungerCritical = newHunger < 20f
            val energyCritical = newEnergy < 20f
            val hygieneCritical = newHygiene < 20f

            if (hungerCritical || energyCritical || hygieneCritical) {
                newHappiness = (newHappiness - 10f * cycles).coerceAtLeast(0f)
            }

            state.copy(
                hunger = newHunger,
                energy = newEnergy,
                hygiene = newHygiene,
                happiness = newHappiness
            )
        }
    }

    // =============================================
    // HEALTH CHECK
    // =============================================

    fun checkPetHealth(): Boolean {
        val state = _petState.value
        var criticalCount = 0
        if (state.hunger < 20f) criticalCount++
        if (state.energy < 20f) criticalCount++
        if (state.hygiene < 20f) criticalCount++
        if (state.happiness < 20f) criticalCount++

        val isSick = criticalCount >= 2
        if (isSick != state.isSick) {
            _petState.update { it.copy(isSick = isSick) }
            if (isSick) {
                _toastMessage.value = "⚠️ Seu pet está doente! Cuide dele!"
            }
        }
        return isSick
    }

    // =============================================
    // SAVE / LOAD (SharedPreferences)
    // =============================================

    fun saveGameState() {
        val state = _petState.value
        prefs.edit().apply {
            putFloat("hunger", state.hunger)
            putFloat("energy", state.energy)
            putFloat("hygiene", state.hygiene)
            putFloat("happiness", state.happiness)
            putString("petName", state.petName)
            putInt("petAge", state.petAge)
            putInt("coins", state.coins)
            putInt("level", state.level)
            putBoolean("isSick", state.isSick)
            putLong("lastUpdateTime", System.currentTimeMillis())
            apply()
        }
        Log.d(TAG, "💾 Game state salvo.")
    }

    private fun loadGameState() {
        if (!prefs.contains("hunger")) {
            Log.d(TAG, "Nenhum save encontrado. Usando estado padrão.")
            return
        }

        val savedState = PetState(
            hunger = prefs.getFloat("hunger", 100f),
            energy = prefs.getFloat("energy", 100f),
            hygiene = prefs.getFloat("hygiene", 100f),
            happiness = prefs.getFloat("happiness", 100f),
            petName = prefs.getString("petName", "Meu Pet") ?: "Meu Pet",
            petAge = prefs.getInt("petAge", 0),
            coins = prefs.getInt("coins", 50),
            level = prefs.getInt("level", 1),
            isSick = prefs.getBoolean("isSick", false),
            lastUpdateTime = prefs.getLong("lastUpdateTime", System.currentTimeMillis())
        )

        // Calcular decay offline
        val now = System.currentTimeMillis()
        val elapsedMs = now - savedState.lastUpdateTime
        val offlineCycles = (elapsedMs / DECAY_INTERVAL_MS).toInt()

        _petState.value = savedState

        if (offlineCycles > 0) {
            Log.d(TAG, "⏰ Offline por ${elapsedMs / 1000}s → aplicando $offlineCycles ciclos de decay")
            applyDecay(offlineCycles.coerceAtMost(100)) // Cap em 100 ciclos (~50 min)
            checkPetHealth()
        }

        Log.d(TAG, "📂 Game state carregado com sucesso.")
    }
}
