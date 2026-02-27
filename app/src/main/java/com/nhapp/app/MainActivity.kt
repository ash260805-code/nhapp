package com.nhapp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.nhapp.app.ui.theme.LocalThemeState
import com.nhapp.app.ui.theme.NHAPPTheme
import com.nhapp.app.ui.theme.ThemeState
import androidx.navigation.compose.rememberNavController
import com.nhapp.app.ui.NavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeState = remember { ThemeState() }
            CompositionLocalProvider(LocalThemeState provides themeState) {
                NHAPPTheme(darkTheme = themeState.isDarkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val navController = rememberNavController()
                        NavGraph(navController = navController)
                    }
                }
            }
        }
    }
}
