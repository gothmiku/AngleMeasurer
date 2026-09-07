package com.example.anglemeasurer.ui.shapes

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

@Composable
fun NeumorphicButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val lightShadowColor = if (backgroundColor.red > 0.5f) Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f)
    val darkShadowColor = Color.Black.copy(alpha = 0.3f)

    Box(
        modifier = modifier
            .drawBehind {
                val shadowRadius = 4.dp.toPx()
                val offset = 4.dp.toPx()
                
                drawIntoCanvas { canvas ->
                    val paint = Paint()
                    val frameworkPaint = paint.asFrameworkPaint()
                    
                    // Dark shadow
                    frameworkPaint.color = darkShadowColor.toArgb()
                    frameworkPaint.setShadowLayer(shadowRadius, offset, offset, darkShadowColor.toArgb())
                    canvas.drawRoundRect(0f, 0f, size.width, size.height, 12.dp.toPx(), 12.dp.toPx(), paint)
                    
                    // Light shadow
                    frameworkPaint.color = lightShadowColor.toArgb()
                    frameworkPaint.setShadowLayer(shadowRadius, -offset, -offset, lightShadowColor.toArgb())
                    canvas.drawRoundRect(0f, 0f, size.width, size.height, 12.dp.toPx(), 12.dp.toPx(), paint)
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
