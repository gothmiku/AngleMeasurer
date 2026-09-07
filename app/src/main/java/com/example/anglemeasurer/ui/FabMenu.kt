package com.example.anglemeasurer.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.anglemeasurer.ui.shapes.NeumorphicButton

@Composable
fun FabMenu(
    isDarkMode: Boolean,
    isLocked: Boolean,
    onThemeToggle: () -> Unit,
    onAboutClick: () -> Unit,
    onLockToggle: () -> Unit,
    onBaselineToggle: () -> Unit,
    backgroundColor: Color = MaterialTheme.colorScheme.surface
) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 45f else 0f, label = "FabRotation")

    Column(
        horizontalAlignment = Alignment.End,
        modifier = Modifier.padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeumorphicButton(
                        backgroundColor = backgroundColor,
                        onClick = onThemeToggle
                    ) {
                        Icon(
                            if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }

                    NeumorphicButton(
                        backgroundColor = backgroundColor,
                        onClick = onAboutClick
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "About")
                    }

                    NeumorphicButton(
                        backgroundColor = backgroundColor,
                        onClick = onLockToggle
                    ) {
                        Icon(
                            if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Toggle Lock",
                            tint = if (isLocked) Color.Red else LocalContentColor.current
                        )
                    }

                    NeumorphicButton(
                        backgroundColor = backgroundColor,
                        onClick = onBaselineToggle
                    ) {
                        Icon(Icons.Default.SwapCalls, contentDescription = "Toggle Baseline")
                    }
                }
            }

            FloatingActionButton(
                onClick = { expanded = !expanded },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Menu",
                    modifier = Modifier.rotate(rotation)
                )
            }
        }
    }
}
