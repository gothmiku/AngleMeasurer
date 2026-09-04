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
    uniform float uBaselineAngle;
    uniform vec4 uFillColor;
    uniform vec4 uBackgroundColor;

    float taperedLine(vec2 p, vec2 a, vec2 b, float widthMax, bool isDiameter) {
        vec2 pa = p - a, ba = b - a;
        float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
        float d = length(pa - ba * h);
        
        // Tapering logic
        float taper = 0.0;
        if (isDiameter) {
            // Thick in the middle (h=0.5), thin at ends (h=0, h=1)
            taper = 1.0 - abs(h - 0.5) * 2.0;
        } else {
            // Thick at center (h=0), thin at tip (h=1)
            taper = 1.0 - h;
        }
        
        // Smoothly fade the width and alpha
        float width = widthMax * (0.2 + 0.8 * taper);
        float alpha = taper;
        
        return smoothstep(width, width - 1.2 / min(uResolution.x, uResolution.y), d) * alpha;
    }

    vec4 main(vec2 fragCoord) {
        float minRes = min(uResolution.x, uResolution.y);
        vec2 uv = (fragCoord - 0.5 * uResolution) / minRes;
        float dist = length(uv);
        
        // Soft circle boundary mask
        float circleMask = smoothstep(0.452, 0.448, dist);

        // Radial gradient: Transparent in center, increasing towards edge
        float radialAlpha = smoothstep(0.0, 0.45, dist);
        vec4 color = uBackgroundColor;
        color.a *= (0.2 + 0.8 * radialAlpha);

        // Calculate current pixel angle in degrees [0, 360]
        float pixelAngle = degrees(atan(-uv.y, uv.x));
        pixelAngle = mod(pixelAngle + 360.0, 360.0);

        // Normalized angles
        float normBaseline = mod(uBaselineAngle + 360.0, 360.0);
        float startAngle = normBaseline;

        // Sector fill logic
        float angleDist = mod(pixelAngle - startAngle + 360.0, 360.0);
        float totalAngle = uAngle;
        float sectorMask = 0.0;
        if (totalAngle >= 0.0) {
            sectorMask = smoothstep(0.0, 0.5, angleDist) * smoothstep(totalAngle, totalAngle - 0.5, angleDist);
        } else {
            float revDist = mod(startAngle - pixelAngle + 360.0, 360.0);
            sectorMask = smoothstep(0.0, 0.5, revDist) * smoothstep(-totalAngle, -totalAngle - 0.5, revDist);
        }

        // Apply sector fill with radial gradient
        color = mix(color, uFillColor, 0.5 * sectorMask * radialAlpha);

        // Draw reference diameter line (rotates with baseline) - Tapered & Stylish
        float baseRad = radians(uBaselineAngle);
        vec2 baseDir = vec2(cos(baseRad), -sin(baseRad));
        float referenceLine = taperedLine(uv, -baseDir * 0.44, baseDir * 0.44, 0.005, true);
        color = mix(color, vec4(1.0, 1.0, 1.0, 1.0), referenceLine);

        // Draw rotating radius line - Tapered & Stylish
        float activeRad = radians(uBaselineAngle + uAngle);
        vec2 endPoint = vec2(cos(activeRad), -sin(activeRad)) * 0.44;
        float radiusLine = taperedLine(uv, vec2(0.0), endPoint, 0.005, false);
        color = mix(color, vec4(1.0, 1.0, 1.0, 1.0), radiusLine);

        // Final application of boundary mask to ensure clean edges and no extra lines
        return color * circleMask;
    }
"""

@Composable
fun AngleVisualizer(
    angle: Float,
    baselineAngle: Float = 0f,
    fillColor: Color = Color.Red,
    backgroundColor: Color = Color.Transparent,
    modifier: Modifier = Modifier.size(200.dp)
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(ANGLE_SHADER_SRC) }
        
        Canvas(modifier = modifier) {
            shader.setFloatUniform("uResolution", size.width, size.height)
            shader.setFloatUniform("uAngle", angle)
            shader.setFloatUniform("uBaselineAngle", baselineAngle)
            shader.setFloatUniform("uFillColor", fillColor.red, fillColor.green, fillColor.blue, fillColor.alpha)
            shader.setFloatUniform("uBackgroundColor", backgroundColor.red, backgroundColor.green, backgroundColor.blue, backgroundColor.alpha)
            
            drawRect(brush = ShaderBrush(shader))
        }
    } else {
        Canvas(modifier = modifier) {
            drawCircle(color = Color.Gray, radius = size.minDimension / 2, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        }
    }
}
