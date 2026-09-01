package com.example.anglemeasurer.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val FastOutLinearInEasingInverted: Easing = CubicBezierEasing(0.2f, 0.7f, 1.0f, 1.0f)

object CustomBrush{
    fun backgroundFade(
        backgroundColor: Color,
        steps: Int = 10,
        easing: Easing = FastOutLinearInEasing // High concentration early, drops off fast at the end
    ): Brush {
        val colors = List(steps) { i ->
            val fraction = i.toFloat() / (steps - 1)
            // Transform linear fraction into an eased alpha value
            val alpha = 1f - easing.transform(fraction)
            backgroundColor.copy(alpha = alpha)
        }
        return Brush.verticalGradient(colors)
    }

    @Composable
    fun backgroundFade(): Brush {
        return backgroundFade(MaterialTheme.colorScheme.background)
    }


    fun backgroundFadeInvert(
        backgroundColor: Color,
        steps: Int = 10,
        easing: Easing = FastOutLinearInEasingInverted // High concentration early, drops off fast at the end
    ): Brush {
        val colors = List(steps) { i ->
            val fraction = i.toFloat() / (steps - 1)
            // Transform linear fraction into an eased alpha value
            val alpha = easing.transform(fraction)
            backgroundColor.copy(alpha = alpha)
        }
        return Brush.verticalGradient(colors)
    }

    @Composable
    fun backgroundFadeInvert(): Brush {
        return backgroundFadeInvert(MaterialTheme.colorScheme.background)
    }



}