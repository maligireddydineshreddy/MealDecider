package com.mealdecider.ui.screens.dishes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mealdecider.domain.model.MealType
import com.mealdecider.ui.components.*
import com.mealdecider.ui.theme.*

@Composable
fun AddEditDishScreen(
    viewModel: AddEditDishViewModel,
    dishId: Long?,
    onNavigateUp: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(dishId) {
        if (dishId != null && dishId != 0L) viewModel.loadDish(dishId)
    }

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) onNavigateUp()
    }

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateUp) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(Modifier.width(8.dp))
                GradientText(
                    text = if (state.isEditMode) "Edit Dish" else "Add Dish",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Dish name field
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionLabel(text = "Dish Name")
                        Spacer(Modifier.height(12.dp))
                        Box {
                            OutlinedTextField(
                                value = state.name,
                                onValueChange = viewModel::setName,
                                placeholder = {
                                    Text("e.g. Chapati with chicken curry", color = TextMuted)
                                },
                                isError = state.nameError != null,
                                supportingText = state.nameError?.let {
                                    { Text(it, color = ErrorRed) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentOrange,
                                    unfocusedBorderColor = GlassBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = AccentOrange,
                                    focusedContainerColor = GlassWhite08,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true
                            )
                        }

                        // Suggestions dropdown
                        AnimatedVisibility(
                            visible = state.nameSuggestions.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceVariantDark)
                                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                            ) {
                                state.nameSuggestions.forEach { suggestion ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectSuggestion(suggestion) }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("🔍", fontSize = 14.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = suggestion,
                                            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                                        )
                                    }
                                    GlassDivider()
                                }
                            }
                        }
                    }
                }

                // Category picker
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionLabel(text = "Category")
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MealType.entries.forEach { mealType ->
                                val isSelected = state.category == mealType
                                val accentColor = mealType.accentColor()
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSelected) accentColor.copy(0.2f) else GlassWhite08
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) accentColor.copy(0.6f) else GlassBorder,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { viewModel.setCategory(mealType) }
                                        .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(mealType.emoji, fontSize = 22.sp)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = mealType.displayName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isSelected) accentColor else TextMuted,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        )
                                        if (isSelected) {
                                            Spacer(Modifier.height(4.dp))
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                tint = accentColor,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Preference slider
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SectionLabel(text = "Preference")
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${preferenceEmoji(state.preference)} ${preferenceLabel(state.preference)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = AccentOrange,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "${state.preference}/5",
                                style = MaterialTheme.typography.labelLarge.copy(color = TextMuted)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Slider(
                            value = state.preference.toFloat(),
                            onValueChange = { viewModel.setPreference(it.toInt()) },
                            valueRange = 1f..5f,
                            steps = 3,
                            colors = SliderDefaults.colors(
                                thumbColor = AccentOrange,
                                activeTrackColor = AccentOrange,
                                inactiveTrackColor = GlassWhite16,
                                activeTickColor = AccentAmber,
                                inactiveTickColor = GlassWhite08
                            )
                        )
                        // Emoji row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("😐", "🙂", "😊", "😋", "😍").forEachIndexed { index, emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = if (state.preference == index + 1) 22.sp else 16.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Higher preference = shown more often",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                }

                // Save button
                GradientButton(
                    text = if (state.isSaving) "Saving..." else if (state.isEditMode) "Save Changes" else "Add Dish",
                    onClick = { viewModel.save() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving
                )

                Spacer(Modifier.height(40.dp))
            }
        }

        // Duplicate warning dialog
        if (state.showDuplicateWarning) {
            AlertDialog(
                onDismissRequest = viewModel::dismissDuplicateWarning,
                containerColor = SurfaceVariantDark,
                title = { Text("Dish already exists", color = TextPrimary) },
                text = { Text(state.duplicateMessage, color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = { viewModel.save(forceAdd = true) }) {
                        Text("Add Anyway", color = AccentOrange)
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissDuplicateWarning) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            color = TextMuted,
            letterSpacing = 1.5.sp
        )
    )
}

private fun preferenceEmoji(pref: Int) = when (pref) {
    1 -> "😐"; 2 -> "🙂"; 3 -> "😊"; 4 -> "😋"; else -> "😍"
}

private fun preferenceLabel(pref: Int) = when (pref) {
    1 -> "Rarely"; 2 -> "Okay"; 3 -> "Good"; 4 -> "Like it"; else -> "Love it"
}

private fun MealType.accentColor() = when (this) {
    MealType.BREAKFAST -> BreakfastYellow
    MealType.LUNCH -> LunchGreen
    MealType.DINNER -> DinnerPurple
}
