package com.mealdecider.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mealdecider.domain.model.AppSettings
import com.mealdecider.domain.model.MealType
import com.mealdecider.ui.components.*
import com.mealdecider.ui.theme.*

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val settings by viewModel.settings.collectAsState()

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                text = "SETTINGS",
                style = MaterialTheme.typography.labelMedium.copy(color = TextMuted, letterSpacing = 2.sp)
            )
            GradientText(text = "Preferences", style = MaterialTheme.typography.headlineLarge)

            Spacer(Modifier.height(28.dp))

            // Repetition Control
            SettingSection(icon = Icons.Default.Refresh, title = "Repetition Control") {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cooldown Period", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Skip dishes eaten within this many days",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }
                        Text(
                            text = "${settings.repetitionDays}d",
                            style = MaterialTheme.typography.headlineSmall.copy(color = AccentOrange)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Slider(
                        value = settings.repetitionDays.toFloat(),
                        onValueChange = { viewModel.setRepetitionDays(it.toInt()) },
                        valueRange = 0f..7f,
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentOrange,
                            activeTrackColor = AccentOrange,
                            inactiveTrackColor = GlassWhite16
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0 days", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                        Text("7 days", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    }
                    if (settings.repetitionDays == 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "⚠️ Dishes can repeat every day",
                            style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Notifications
            SettingSection(icon = Icons.Default.Notifications, title = "Notifications") {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MealNotificationRow(
                        mealType = MealType.BREAKFAST,
                        enabled = settings.breakfastEnabled,
                        hour = settings.breakfastHour,
                        minute = settings.breakfastMinute,
                        onToggle = viewModel::setBreakfastEnabled,
                        onTimeChanged = viewModel::setBreakfastTime
                    )
                    GlassDivider(modifier = Modifier.padding(vertical = 8.dp))
                    MealNotificationRow(
                        mealType = MealType.LUNCH,
                        enabled = settings.lunchEnabled,
                        hour = settings.lunchHour,
                        minute = settings.lunchMinute,
                        onToggle = viewModel::setLunchEnabled,
                        onTimeChanged = viewModel::setLunchTime
                    )
                    GlassDivider(modifier = Modifier.padding(vertical = 8.dp))
                    MealNotificationRow(
                        mealType = MealType.DINNER,
                        enabled = settings.dinnerEnabled,
                        hour = settings.dinnerHour,
                        minute = settings.dinnerMinute,
                        onToggle = viewModel::setDinnerEnabled,
                        onTimeChanged = viewModel::setDinnerTime
                    )
                }
            }

            Spacer(Modifier.height(40.dp))

            // App info footer
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🍽️", fontSize = 28.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "MealDecider v1.0",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextDisabled)
                    )
                    Text(
                        text = "Fully offline · No images · Just food",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextDisabled)
                    )
                }
            }

            Spacer(Modifier.height(100.dp))
        }
    }
}

@Composable
private fun SettingSection(
    icon: ImageVector,
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AccentOrangeLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AccentOrange, modifier = Modifier.size(18.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        GlassDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        content()
    }
}

@Composable
private fun MealNotificationRow(
    mealType: MealType,
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onToggle: (Boolean) -> Unit,
    onTimeChanged: (Int, Int) -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }
    val accentColor = mealType.accentColor()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(mealType.emoji, fontSize = 16.sp)
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                mealType.displayName,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = if (enabled) TextPrimary else TextMuted
                )
            )
            Text(
                text = if (enabled) formatTime(hour, minute) else "Off",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (enabled) accentColor else TextDisabled
                ),
                modifier = if (enabled) Modifier.clickable { showTimePicker = true } else Modifier
            )
        }

        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = GlassWhite16
            )
        )
    }

    if (showTimePicker) {
        TimePickerDialog(
            initialHour = hour,
            initialMinute = minute,
            onConfirm = { h, m ->
                onTimeChanged(h, m)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceVariantDark,
        title = { Text("Set notification time", color = TextPrimary) },
        text = {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = SurfaceDark,
                        clockDialSelectedContentColor = Color.White,
                        selectorColor = AccentOrange,
                        timeSelectorSelectedContainerColor = AccentOrangeLight,
                        timeSelectorSelectedContentColor = AccentOrange
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text("OK", color = AccentOrange)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

private fun formatTime(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val h = if (hour % 12 == 0) 12 else hour % 12
    val m = minute.toString().padStart(2, '0')
    return "$h:$m $amPm"
}

private fun MealType.accentColor() = when (this) {
    MealType.BREAKFAST -> BreakfastYellow
    MealType.LUNCH -> LunchGreen
    MealType.DINNER -> DinnerPurple
}
