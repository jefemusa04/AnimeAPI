package com.example.animeapi.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
private val DarkColorScheme = darkColorScheme(
    primary = ImdbBlack,             // Color de la TopAppBar y BottomBar
    onPrimary = ImdbWhite,           // Color de los iconos en las barras
    background = ImdbBlack,          // Fondo de la pantalla
    surface = ImdbCharcoal,          // Color de fondo de las tarjetas (Cards)
    onSurface = ImdbWhite,           // Color del texto sobre las tarjetas
    secondary = ImdbYellow,          // Color de acento (estrella, etc.)
    onSecondary = ImdbBlack,         // Texto sobre los acentos amarillos
    onBackground = ImdbWhite,        // Texto principal sobre el fondo
)


private val LightColorScheme = lightColorScheme(
    primary = ImdbWhitePure,      // Color de la TopAppBar y BottomBar
    onPrimary = ImdbBlackPure,    // Color de los iconos sobre las barras (negro)
    background = ImdbWhiteOff,    // Fondo de la pantalla (blanco roto)
    surface = ImdbWhitePure,      // Color de fondo de las tarjetas (blanco puro)
    onSurface = ImdbBlackPure,    // Color del texto sobre las tarjetas (negro)
    secondary = ImdbYellow,       // El acento amarillo funciona bien en ambos temas
    onSecondary = ImdbBlackPure,  // Texto sobre los acentos amarillos (negro)
    onBackground = ImdbBlackPure, // Texto principal sobre el fondo (negro)
)

@Composable
fun AnimeAPITheme(
    darkTheme: Boolean = true,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}