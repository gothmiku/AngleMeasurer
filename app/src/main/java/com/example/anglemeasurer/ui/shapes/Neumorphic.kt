package com.example.anglemeasurer.ui.shapes

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.anglemeasurer.ui.theme.lightShadowLightTheme
import com.example.anglemeasurer.ui.theme.darkShadowLightTheme
import com.example.anglemeasurer.ui.theme.lightShadowDarkTheme
import com.example.anglemeasurer.ui.theme.darkShadowDarkTheme

@Composable
fun NeumorphicButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    // Determine shadow colors based on background luminance
    val isLight = backgroundColor.red > 0.5f || backgroundColor.green > 0.5f || backgroundColor.blue > 0.5f
    
    val lightShadowColor = if (isLight) lightShadowLightTheme else lightShadowDarkTheme
    val darkShadowColor = if (isLight) darkShadowLightTheme else darkShadowDarkTheme

    Box(
        modifier = modifier
            .drawBehind {
                val shadowRadius = 6.dp.toPx()
                val offset = 4.dp.toPx()
                
                drawIntoCanvas { canvas ->
                    val paint = Paint()
                    val frameworkPaint = paint.asFrameworkPaint()
                    
                    // Set blur filter for soft neumorphic look
                    frameworkPaint.maskFilter = BlurMaskFilter(shadowRadius, BlurMaskFilter.Blur.NORMAL)

                    // Dark shadow (Bottom-Right)
                    frameworkPaint.color = darkShadowColor.toArgb()
                    canvas.drawRoundRect(offset, offset, size.width + offset, size.height + offset, 12.dp.toPx(), 12.dp.toPx(), paint)
                    
                    // Light shadow (Top-Left)
                    frameworkPaint.color = lightShadowColor.toArgb()
                    canvas.drawRoundRect(-offset, -offset, size.width - offset, size.height - offset, 12.dp.toPx(), 12.dp.toPx(), paint)
                }
            }
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        content()
    }
}
