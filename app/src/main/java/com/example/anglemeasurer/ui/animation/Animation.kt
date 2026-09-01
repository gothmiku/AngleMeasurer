package com.example.anglemeasurer.ui.animation

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.IntOffset

object AnimationConfig{
    const val GlobalAnimationDefault = 500
    const val GlobalAnimationFast = 300
    const val GlobalAnimationFastest = 150

    val FadeIOAnimation : FiniteAnimationSpec<Float> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
    val SlideIOAnimation : FiniteAnimationSpec<IntOffset> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
}
