package com.nhapp.app.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// Global dark mode state that can be toggled from any screen
class ThemeState {
    var isDarkMode by mutableStateOf(false)

    fun toggle() {
        isDarkMode = !isDarkMode
    }
}

val LocalThemeState = compositionLocalOf { ThemeState() }
