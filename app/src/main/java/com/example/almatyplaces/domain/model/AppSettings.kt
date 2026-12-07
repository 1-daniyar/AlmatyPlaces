package com.example.almatyplaces.domain.model

enum class ThemeMode { System, Light, Dark }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val sortByName: Boolean = false
)
