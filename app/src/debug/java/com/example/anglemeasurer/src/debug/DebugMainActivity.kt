package com.example.anglemeasurer.src.debug

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anglemeasurer.src.AboutActivity
import com.example.anglemeasurer.src.BaselineMode
import com.example.anglemeasurer.src.MeasurementMode
import com.example.anglemeasurer.src.viewmodels.AngleViewModel
import com.example.anglemeasurer.src.viewmodels.SettingsViewModel
import com.example.anglemeasurer.ui.FabMenu
import com.example.anglemeasurer.ui.VibrationHandler
import com.example.anglemeasurer.ui.shader.AngleVisualizer
import com.example.anglemeasurer.ui.shader.BackgroundVisualizer
import com.example.anglemeasurer.ui.animation.AnimationConfig
import com.example.anglemeasurer.ui.shapes.CustomBrush
import com.example.anglemeasurer.ui.shapes.NeumorphicButton
import com.example.anglemeasurer.ui.theme.AngleMeasurerTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

class DebugMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val isDarkMode by settingsViewModel.isDarkMode.observeAsState(true)

            Crossfade(targetState = isDarkMode, label = "ThemeTransition") { dark ->
                AngleMeasurerTheme(darkTheme = dark) {
                    val viewModel: AngleViewModel = viewModel()
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        MeasureTest(viewModel, settingsViewModel, Modifier.padding(innerPadding))
                    }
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
            color = MaterialTheme.colorScheme.onBackground,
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
                .padding(vertical = 12.dp)
                // Use a compositing alpha mask for high-quality immersive fading
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    // Mask the top and bottom with a transparent-to-opaque gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.2f to Color.Black,
                            0.8f to Color.Black,
                            1f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessLow))
        ) {
            val valueString = value.toString()
            valueString.forEach { char ->
                Digit(char = char, isIncreasing = isIncreasing)
            }
            Text(
                text = "°",
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MeasureTest(
    viewModel: AngleViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val angleData by viewModel.angleData.collectAsState()
    val isLocked: Boolean by settingsViewModel.lock.observeAsState(false)
    val isDarkMode: Boolean by settingsViewModel.isDarkMode.observeAsState(true)
    val targetAngle by settingsViewModel.targetAngle.observeAsState(0)
    val isTargetEnabled by settingsViewModel.isTargetEnabled.observeAsState(false)
    val context = LocalContext.current

    // Smooth the angle update
    val smoothedAngle by animateFloatAsState(
        targetValue = angleData.angle.toFloat(),
        animationSpec = tween(500, easing = LinearOutSlowInEasing),
        label = "SmoothedAngle"
    )

    // Refactored Vibration Logic
    VibrationHandler(
        currentAngle = smoothedAngle.roundToInt(),
        targetAngle = targetAngle,
        isTargetEnabled = isTargetEnabled
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Global background animation
        BackgroundVisualizer()

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val baselineAngle = if (angleData.baseline == BaselineMode.HORIZONTAL) 0f else 90f

            Box(contentAlignment = Alignment.Center) {
                // Background Layer: The measurement text
                // We clip to circle to prevent rectangular vignettes from bleeding out
                Box(modifier = Modifier.clip(CircleShape)) {
                    Measure(value = smoothedAngle.roundToInt())
                }
                
                // Top Layer: The shader (Fully transparent background, on top to mask text artifacts)
                AngleVisualizer(
                    angle = smoothedAngle,
                    baselineAngle = baselineAngle,
                    fillColor = MaterialTheme.colorScheme.primary,
                    lineColor = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text("Mode: ${angleData.mode}", fontSize = 16.sp)
            Text("Baseline: ${angleData.baseline}", fontSize = 16.sp)
            if (isTargetEnabled) {
                Text("Target: $targetAngle°", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            if (isLocked) {
                Text("LOCKED", color = Color.Red, fontWeight = FontWeight.Bold)
            }
        }

        // Top Right Target Button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(24.dp)
        ) {
            var showMenu by remember { mutableStateOf(false) }
            
            NeumorphicButton(
                backgroundColor = MaterialTheme.colorScheme.background,
                onClick = { showMenu = true }
            ) {
                Icon(
                    imageVector = Icons.Default.TrackChanges,
                    contentDescription = "Set Target",
                    tint = if (isTargetEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                DropdownMenuItem(
                    text = { Text("None") },
                    onClick = {
                        settingsViewModel.setTargetEnabled(false)
                        showMenu = false
                    }
                )
                listOf(0, 30, 45, 60, 90).forEach { angle ->
                    DropdownMenuItem(
                        text = { Text("$angle°") },
                        onClick = {
                            settingsViewModel.setTargetAngle(angle)
                            settingsViewModel.setTargetEnabled(true)
                            showMenu = false
                        }
                    )
                }
            }
        }

        FabMenu(
            isDarkMode = isDarkMode,
            isLocked = isLocked,
            onThemeToggle = { settingsViewModel.switchDarkMode() },
            onAboutClick = {
                context.startActivity(Intent(context, AboutActivity::class.java))
            },
            onLockToggle = {
                val nextLockState = !isLocked
                settingsViewModel.setLock(nextLockState)
                viewModel.setLocked(nextLockState)
            },
            onBaselineToggle = {
                val nextBaseline = if (angleData.baseline == BaselineMode.HORIZONTAL) 
                    BaselineMode.VERTICAL else BaselineMode.HORIZONTAL
                viewModel.setBaseline(nextBaseline)
            }
        )
    }
}

fun incrementer(num : Int) : Int{
    return num+1
}