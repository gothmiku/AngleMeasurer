package com.example.anglemeasurer.ui.shader

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.unit.dp
import org.intellij.lang.annotations.Language

@Language("AGSL")
const val ANGLE_SHADER_SRC = """
    uniform float2 uResolution;
    uniform float uAngle;
    uniform vec4 uFillColor;

    vec4 main(vec2 fragCoord) {
        vec2 uv = (fragCoord - 0.5 * uResolution) / min(uResolution.x, uResolution.y);
        float dist = length(uv);
        
        if (dist > 0.45) {
            return vec4(0.0);
        }

        // Background of the circle
        vec4 color = vec4(0.1, 0.1, 0.1, 0.3);

        // Calculate current pixel angle in degrees [0, 360]
        float pixelAngle = degrees(atan(-uv.y, uv.x));
        if (pixelAngle < 0.0) pixelAngle += 360.0;

        // Target angle from sensors
        float targetAngle = mod(uAngle, 360.0);
        if (targetAngle < 0.0) targetAngle += 360.0;

        // Fill the gap between horizontal (0 degrees) and targetAngle
        // Wedge from 0 to targetAngle
        bool inGap = false;
        float start = 0.0;
        float end = targetAngle;
        
        if (targetAngle > 180.0) {
            start = targetAngle;
            end = 360.0;
        }

        if (pixelAngle >= start && pixelAngle <= end) {
            inGap = true;
        }
        
        if (inGap) {
            color = mix(color, uFillColor, 0.6);
        }

        // Draw horizontal diameter line (static)
        if (abs(uv.y) < 0.004 && dist < 0.44) {
            color = vec4(1.0, 1.0, 1.0, 1.0);
        }

        // Draw rotating radius line
        float rad = radians(uAngle);
        vec2 dir = vec2(cos(rad), -sin(rad));
        float projection = dot(uv, dir);
        vec2 closestPoint = dir * clamp(projection, 0.0, 0.44);
        if (length(uv - closestPoint) < 0.006) {
            color = vec4(1.0, 1.0, 1.0, 1.0);
        }

        return color;
    }
"""

@Composable
fun AngleVisualizer(
    angle: Float,
    fillColor: Color = Color.Red,
    modifier: Modifier = Modifier.size(200.dp)
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(ANGLE_SHADER_SRC) }
        
        Canvas(modifier = modifier) {
            shader.setFloatUniform("uResolution", size.width, size.height)
            shader.setFloatUniform("uAngle", angle)
            shader.setFloatUniform("uFillColor", fillColor.red, fillColor.green, fillColor.blue, fillColor.alpha)
            
            drawRect(brush = ShaderBrush(shader))
        }
    } else {
        // Fallback for older versions if needed, or just a placeholder
        Canvas(modifier = modifier) {
            drawCircle(color = Color.Gray, radius = size.minDimension / 2, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        }
    }
}
