package com.example.anglemeasurer.ui.shader

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import org.intellij.lang.annotations.Language

@Language("AGSL")
const val BACKGROUND_SHADER_SRC = """
    uniform float2 uResolution;
    uniform float uTime;
    uniform vec4 uColor1;
    uniform vec4 uColor2;
    uniform float uBlobSize;

    float hash(vec2 p) {
        return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
    }

    // Periodic noise for perfect looping over 2PI
    float periodicNoise(vec2 p, float time) {
        float radius = 1.0;
        // Use 3D space to loop by rotating around an axis
        vec3 p3 = vec3(p, 0.0) + vec3(cos(time) * radius, sin(time) * radius, 0.0);
        
        vec3 i = floor(p3);
        vec3 f = fract(p3);
        f = f * f * (3.0 - 2.0 * f);
        
        float n = mix(
            mix(mix(hash(i.xy + vec2(0,0)), hash(i.xy + vec2(1,0)), f.x),
                mix(hash(i.xy + vec2(0,1)), hash(i.xy + vec2(1,1)), f.x), f.y),
            mix(mix(hash(i.xy + vec2(0,0) + 7.1), hash(i.xy + vec2(1,0) + 7.1), f.x),
                mix(hash(i.xy + vec2(0,1) + 7.1), hash(i.xy + vec2(1,1)), f.x), f.y),
            f.z
        );
        return n;
    }

    vec4 main(vec2 fragCoord) {
        vec2 uv = fragCoord / uResolution;
        float t = uTime;
        
        // Turbulence with perfect looping (multipliers are integers for 2PI loop)
        float n = periodicNoise(uv * 3.0, t);
        vec2 displacedUv = uv + vec2(n * 0.008);

        // Animate two smaller blobs within a central safe zone (0.2 to 0.8)
        // Multipliers MUST be integers for 2PI looping
        vec2 center1 = vec2(0.5 + sin(t * 1.0) * 0.15, 0.5 + cos(t * 1.0) * 0.15);
        vec2 center2 = vec2(0.5 + cos(t * 2.0) * 0.15, 0.5 + sin(t * 1.0) * 0.15);

        // Blobs with adjustable size
        float blob1 = smoothstep(uBlobSize, 0.0, length(displacedUv - center1));
        float blob2 = smoothstep(uBlobSize, 0.0, length(displacedUv - center2));

        vec4 color1 = uColor1 * blob1;
        vec4 color2 = uColor2 * blob2;
        
        vec4 finalColor = color1 + color2;
        finalColor *= 0.5;

        // Grainy noise effect (loops with t)
        float grain = (hash(fragCoord + sin(t)) - 0.5) * 0.04;
        finalColor.rgb += grain;

        return finalColor;
    }
"""

@Composable
fun BackgroundVisualizer(
    modifier: Modifier = Modifier.fillMaxSize(),
    blobSize: Float = 0.5f
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(BACKGROUND_SHADER_SRC) }
        val infiniteTransition = rememberInfiniteTransition(label = "BackgroundTime")
        val time by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 6.2831855f, // 2PI
            animationSpec = infiniteRepeatable(
                animation = tween(20000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "Time"
        )

        // Hardcoded Light Blue and Light Red (Coral)
        val color1 = Color(0xFFADD8E6)
        val color2 = Color(0xFFF08080)

        Canvas(modifier = modifier) {
            shader.setFloatUniform("uResolution", size.width, size.height)
            shader.setFloatUniform("uTime", time)
            shader.setFloatUniform("uColor1", color1.red, color1.green, color1.blue, color1.alpha)
            shader.setFloatUniform("uColor2", color2.red, color2.green, color2.blue, color2.alpha)
            shader.setFloatUniform("uBlobSize", blobSize)
            drawRect(brush = ShaderBrush(shader))
        }
    }
}
