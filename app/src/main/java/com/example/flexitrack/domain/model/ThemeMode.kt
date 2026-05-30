package com.example.flexitrack.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    fun displayTitle(): String = when (this) {
        SYSTEM -> "System"
        LIGHT -> "Jasny"
        DARK -> "Ciemny"
    }
}
