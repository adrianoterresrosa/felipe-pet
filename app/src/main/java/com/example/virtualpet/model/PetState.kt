package com.example.virtualpet.model

data class PetState(
    val hunger: Float = 100f,       // 0f a 100f (0 = faminto, 100 = satisfeito)
    val energy: Float = 100f,       // 0f a 100f
    val hygiene: Float = 100f,      // 0f a 100f
    val happiness: Float = 100f,    // 0f a 100f
    val petName: String = "Meu Pet",
    val petAge: Int = 0,            // em dias
    val coins: Int = 50,            // moedas iniciais
    val level: Int = 1,
    val isSick: Boolean = false,
    val isSleeping: Boolean = false,
    val isActionCoolingDown: Boolean = false,
    val lastUpdateTime: Long = System.currentTimeMillis()
)
