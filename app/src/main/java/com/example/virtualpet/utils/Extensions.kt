package com.example.virtualpet.utils

// Extensões de utilidades podem ser criadas aqui
fun Float.format(digits: Int) = "%.${digits}f".format(this)
