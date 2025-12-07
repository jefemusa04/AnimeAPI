package com.example.animeapi.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.animeapi.MainActivity
import com.example.animeapi.R
import com.example.animeapi.ui.theme.AnimeAPITheme
import kotlinx.coroutines.delay

class SplashScreenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnimeAPITheme {
                SplashScreen()
            }
        }
    }

    @Composable
    private fun SplashScreen() {
        // Animación de escala para el logo
        val scale = remember { Animatable(0f) }

        // LaunchedEffect se ejecuta una sola vez cuando el Composable entra en la composición
        LaunchedEffect(key1 = true) {
            // Anima la escala de 0f a 1f en 800 milisegundos
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 800)
            )
            // Espera 1.5 segundos (1500L)
            delay(1500L)
            // Navega a la MainActivity
            startActivity(Intent(this@SplashScreenActivity, MainActivity::class.java))
            // Finaliza la SplashScreenActivity para que el usuario no pueda volver a ella
            finish()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                // Usa el color de fondo de tu tema
                .background(Color(0xFF121212)),
            contentAlignment = Alignment.Center
        ) {

            Image(
                painter = painterResource(id = R.drawable.splash),
                contentDescription = "Fondo de la App", // Cambiamos la descripción, ya no es solo un logo
                modifier = Modifier
                    .fillMaxSize() // La imagen debe intentar llenar todo el espacio disponible
                    .scale(scale.value), // Mantenemos tu animación de "zoom-in"
                contentScale = ContentScale.Fit // Esto es clave: la imagen se recortará si es necesario para llenar el espacio sin deformarse
            )
        }
    }
}
