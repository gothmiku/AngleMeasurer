package com.example.anglemeasurer.src.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anglemeasurer.ui.theme.AngleMeasurerTheme
import com.example.anglemeasurer.ui.animation.AnimationConfig
import com.example.anglemeasurer.ui.shapes.CustomBrush
import com.example.anglemeasurer.src.AngleViewModel
import com.example.anglemeasurer.src.MeasurementMode
import com.example.anglemeasurer.src.BaselineMode
import com.example.anglemeasurer.ui.shader.AngleVisualizer
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

class DebugMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AngleMeasurerTheme {
                val viewModel: AngleViewModel = viewModel()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MeasureTest(viewModel, Modifier.padding(innerPadding))
                }
            }
        }
    }
}





@Composable
fun Digit(char: Char, isIncreasing: Boolean) {
    AnimatedContent(
        targetState = char,
        transitionSpec = {
            val direction = if (isIncreasing) 1 else -1
            (slideInVertically(animationSpec = AnimationConfig.SlideIOAnimation) { height -> height * 5 * direction } +
                    fadeIn(animationSpec = AnimationConfig.FadeIOAnimation)
                    ).togetherWith(
                slideOutVertically(animationSpec = AnimationConfig.SlideIOAnimation) { height -> -height * 5 * direction } +
                        fadeOut(animationSpec = AnimationConfig.FadeIOAnimation)
            ).apply {
                targetContentZIndex = 1f
            }
        },
        label = "DigitTransition"
    ) { targetChar ->
        val blurAmount by transition.animateDp(
            transitionSpec = { tween(400) },
            label = "BlurAnimation"
        ) { state ->
            if (state == EnterExitState.Visible) 0.dp else 8.dp
        }

        Text(
            text = targetChar.toString(),
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.blur(blurAmount).padding(vertical = 10.dp)
        )
    }
}

@Preview
@Composable
fun Measure(value: Int = 0) {
    var previousValue by remember { mutableIntStateOf(value) }
    val isIncreasing = value >= previousValue

    SideEffect {
        previousValue = value
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.clipToBounds()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(vertical = 6.dp)
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessLow))
        ) {
            val valueString = value.toString()
            valueString.forEach { char ->
                Digit(char = char, isIncreasing = isIncreasing)
            }
            Text(
                text = "°",
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Vignettes: Overlaying with significant overlap
        Column(modifier = Modifier.matchParentSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp) // Significant overlap (30dp into the text area)
                    .background(CustomBrush.backgroundFade())
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp) // Significant overlap (30dp into the text area)
                    .background(CustomBrush.backgroundFadeInvert())
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MeasureTest(viewModel: AngleViewModel = viewModel(), modifier: Modifier = Modifier) {
    val angleData by viewModel.angleData.collectAsState()
    var count by remember { mutableIntStateOf(0) }
    var sliderTimer by remember { mutableFloatStateOf(100f)}

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val baselineAngle = if (angleData.baseline == BaselineMode.HORIZONTAL) 0f else 90f
        
        AngleVisualizer(
            angle = angleData.angle.toFloat(),
            baselineAngle = baselineAngle,
            backgroundColor = MaterialTheme.colorScheme.background
        )

        Spacer(modifier = Modifier.height(32.dp))

        Measure(value = angleData.angle)

        Spacer(modifier = Modifier.height(32.dp))

        Row {
            Button(onClick = { viewModel.setMode(MeasurementMode.SIDEWAYS) }) {
                Text("Sideways")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { viewModel.setMode(MeasurementMode.FORWARD_BACKWARD) }) {
                Text("Forward")
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row {
            Button(onClick = { viewModel.setBaseline(BaselineMode.HORIZONTAL) }) {
                Text("Horizontal")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { viewModel.setBaseline(BaselineMode.VERTICAL) }) {
                Text("Vertical")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Active Angle: ${angleData.angle}°", fontSize = 20.sp)
        Text("Mode: ${angleData.mode}", fontSize = 16.sp)
        Text("Baseline: ${angleData.baseline}", fontSize = 16.sp)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = { count += 1 }) {
            Text("Increment Angle (Manual)")
        }
        Measure(value = count)
    }
}

fun incrementer(num : Int) : Int{
    return num+1
}