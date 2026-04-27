package com.mealdecider.ui.screens.dishes

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mealdecider.domain.model.Dish
import com.mealdecider.domain.model.MealType
import com.mealdecider.ui.components.*
import com.mealdecider.ui.theme.*

@Composable
fun DishListScreen(
    viewModel: DishListViewModel,
    onAddDish: () -> Unit,
    onEditDish: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    AppBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MY DISHES",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextMuted,
                                letterSpacing = 2.sp
                            )
                        )
                        GradientText(
                            text = "${state.dishes.size} dishes",
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }
                    // Hidden toggle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (state.showHidden) AccentOrangeLight else GlassWhite08)
                            .border(
                                1.dp,
                                if (state.showHidden) AccentOrange.copy(0.5f) else GlassBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.toggleShowHidden() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (state.showHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = null,
                                tint = if (state.showHidden) AccentOrange else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Hidden",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (state.showHidden) AccentOrange else TextMuted
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Category filter chips
                CategoryFilterRow(
                    selected = state.filterCategory,
                    onSelect = viewModel::setFilter
                )

                Spacer(Modifier.height(16.dp))

                if (state.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AccentOrange)
                    }
                } else if (state.dishes.isEmpty()) {
                    EmptyDishList(onAddDish = onAddDish)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        items(state.dishes, key = { it.id }) { dish ->
                            DishItem(
                                dish = dish,
                                onEdit = { onEditDish(dish.id) },
                                onDelete = { viewModel.requestDelete(dish) },
                                onToggleHidden = { viewModel.toggleHidden(dish) }
                            )
                        }
                    }
                }
            }

            // FAB
            FloatingAddButton(
                onClick = onAddDish,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 24.dp, bottom = 100.dp)
            )
        }

        // Delete confirmation dialog
        state.dishToDelete?.let { dish ->
            DeleteConfirmDialog(
                dishName = dish.name,
                onConfirm = viewModel::confirmDelete,
                onDismiss = viewModel::cancelDelete
            )
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selected: MealType?,
    onSelect: (MealType?) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                label = "All",
                isSelected = selected == null,
                color = AccentOrange,
                onClick = { onSelect(null) }
            )
        }
        items(MealType.entries) { mealType ->
            FilterChip(
                label = "${mealType.emoji} ${mealType.displayName}",
                isSelected = selected == mealType,
                color = mealType.accentColor(),
                onClick = { onSelect(mealType) }
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color.copy(alpha = 0.2f) else GlassWhite08)
            .border(
                1.dp,
                if (isSelected) color.copy(alpha = 0.6f) else GlassBorder,
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isSelected) color else TextSecondary,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        )
    }
}

@Composable
private fun DishItem(
    dish: Dish,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleHidden: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        backgroundAlpha = if (dish.isHidden) 0.04f else 0.08f
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category color strip
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(dish.category.accentColor().copy(if (dish.isHidden) 0.3f else 1f))
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (dish.isHidden) TextMuted else TextPrimary,
                        textDecoration = if (dish.isHidden) TextDecoration.None else null,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryTag(mealType = dish.category)
                    Text(
                        text = "${dish.preferenceEmoji} ${dish.preferenceLabel}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (dish.isHidden) {
                        Text(
                            text = "• Hidden",
                            style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber)
                        )
                    }
                }
            }

            // Preference dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (index < dish.preference)
                                    dish.category.accentColor().copy(if (dish.isHidden) 0.4f else 1f)
                                else Color.White.copy(alpha = 0.1f)
                            )
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Actions
            Row {
                IconButton(onClick = onToggleHidden, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (dish.isHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = if (dish.isHidden) "Unhide" else "Hide",
                        tint = if (dish.isHidden) AccentOrange else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = ErrorRed.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTag(mealType: MealType) {
    val color = mealType.accentColor()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = mealType.displayName,
            style = MaterialTheme.typography.labelSmall.copy(color = color)
        )
    }
}

@Composable
private fun FloatingAddButton(onClick: () -> Unit, modifier: Modifier) {
    Box(
        modifier = modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(AccentOrange, AccentAmber)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Add, contentDescription = "Add dish", tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun EmptyDishList(onAddDish: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🍳", fontSize = 48.sp)
                Spacer(Modifier.height(16.dp))
                Text("No dishes here", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Add your favourite dishes and we'll suggest them for you",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                GradientButton(text = "Add First Dish", onClick = onAddDish, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun DeleteConfirmDialog(
    dishName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceVariantDark,
        title = { Text("Delete Dish?", color = TextPrimary) },
        text = {
            Text(
                text = "\"$dishName\" will be permanently removed.",
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = ErrorRed)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

private fun MealType.accentColor() = when (this) {
    MealType.BREAKFAST -> BreakfastYellow
    MealType.LUNCH -> LunchGreen
    MealType.DINNER -> DinnerPurple
}
