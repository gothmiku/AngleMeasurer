package com.example.anglemeasurer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object CustomBrush{
    fun backgroundFade(backgroundColor: Color): Brush {
        return Brush.verticalGradient(
            colors = listOf(backgroundColor, Color.Transparent)
        )
    }

    @Composable
    fun backgroundFade(): Brush {
        return backgroundFade(MaterialTheme.colorScheme.background)
    }


    fun backgroundFadeInvert(backgroundColor: Color): Brush {
        return Brush.verticalGradient(
            colors = listOf(Color.Transparent, backgroundColor)
        )
    }

    @Composable
    fun backgroundFadeInvert(): Brush {
        return backgroundFadeInvert(MaterialTheme.colorScheme.background)
    }



}