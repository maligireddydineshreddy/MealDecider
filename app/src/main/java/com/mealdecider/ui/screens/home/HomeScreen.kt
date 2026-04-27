package com.mealdecider.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mealdecider.domain.model.MealType
import com.mealdecider.ui.components.*
import com.mealdecider.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAddDish: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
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
                        text = "Meal Suggestion",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextMuted,
                            letterSpacing = 2.sp
                        )
                    )
                    GradientText(
                        text = "What to Cook?",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
                MealTypeBadge(mealType = state.currentMealType)
            }

            Spacer(Modifier.height(20.dp))

            // Meal type selector chips
            MealTypeSelector(
                selected = state.currentMealType,
                onSelect = viewModel::setMealType
            )

            Spacer(Modifier.height(32.dp))

            // Main content area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when {
                    state.noDisheAdded -> EmptyStateCard(
                        emoji = "🍽️",
                        title = "No dishes yet",
                        subtitle = "Add some ${state.currentMealType.displayName.lowercase()} dishes to get started",
                        actionText = "Add a Dish",
                        onAction = onAddDish
                    )
                    state.allHidden -> EmptyStateCard(
                        emoji = "👁️",
                        title = "All dishes hidden",
                        subtitle = "Unhide some dishes from your list to get suggestions",
                        actionText = "Go to Dishes",
                        onAction = onAddDish
                    )
                    state.showSuggestion && state.suggestedDish != null -> {
                        SuggestionSection(
                            dish = state.suggestedDish!!,
                            isTodaysChoice = state.isTodaysChoice,
                            isFallback = state.isFallback,
                            cookSuccess = state.cookSuccess,
                            onCook = viewModel::cookThis,
                            onShuffle = viewModel::shuffle,
                            isLoading = state.isLoading
                        )
                    }
                    else -> IdlePromptCard(
                        mealType = state.currentMealType,
                        isLoading = state.isLoading,
                        onClick = viewModel::getSuggestion
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MealTypeSelector(
    selected: MealType,
    onSelect: (MealType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MealType.entries.forEach { mealType ->
            val isSelected = selected == mealType
            val accentColor = mealType.accentColor()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSelected) accentColor.copy(alpha = 0.2f) else GlassWhite08
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) accentColor.copy(alpha = 0.6f) else GlassBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelect(mealType) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = mealType.emoji, fontSize = 18.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = mealType.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) accentColor else TextMuted,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MealTypeBadge(mealType: MealType) {
    val color = mealType.accentColor()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = "${mealType.emoji} ${mealType.displayName}",
            style = MaterialTheme.typography.labelMedium.copy(color = color)
        )
    }
}

@Composable
private fun IdlePromptCard(
    mealType: MealType,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = mealType.emoji, fontSize = 56.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "What's for\n${mealType.displayName}?",
                style = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Tap to get a suggestion",
                style = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
                color = TextMuted
            )
            Spacer(Modifier.height(28.dp))
            GradientButton(
                text = if (isLoading) "Finding..." else "Suggest a Dish",
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                gradientColors = listOf(mealType.accentColor(), mealType.accentColorLight())
            )
        }
    }
}

@Composable
private fun SuggestionSection(
    dish: com.mealdecider.domain.model.Dish,
    isTodaysChoice: Boolean,
    isFallback: Boolean,
    cookSuccess: Boolean,
    onCook: () -> Unit,
    onShuffle: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Today's choice banner
        AnimatedVisibility(visible = isTodaysChoice) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SuccessGreen.copy(alpha = 0.1f))
                    .border(1.dp, SuccessGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                Text(
                    text = "Today's choice • Already locked in!",
                    style = MaterialTheme.typography.labelMedium.copy(color = SuccessGreen)
                )
            }
        }

        // Fallback warning
        AnimatedVisibility(visible = isFallback && !isTodaysChoice) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WarningAmber.copy(alpha = 0.1f))
                    .border(1.dp, WarningAmber.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                Text(
                    text = "All dishes in cooldown — showing anyway",
                    style = MaterialTheme.typography.labelMedium.copy(color = WarningAmber)
                )
            }
        }

        // Dish card
        AnimatedContent(
            targetState = dish,
            transitionSpec = {
                slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut()
            },
            label = "dish"
        ) { currentDish ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundAlpha = 0.12f,
                borderAlpha = 0.25f
            ) {
                Column(modifier = Modifier.padding(28.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentDish.category.emoji,
                                fontSize = 36.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = currentDish.name,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = currentDish.category.displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                            )
                        }
                        // Preference display
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = currentDish.preferenceEmoji, fontSize = 28.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = currentDish.preferenceLabel,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    GlassDivider()
                    Spacer(Modifier.height(16.dp))

                    // Preference bar
                    PreferenceBar(preference = currentDish.preference)
                }
            }
        }

        // Action buttons
        if (!isTodaysChoice) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GradientButton(
                    text = if (cookSuccess) "Saved! ✓" else "Cook This",
                    onClick = onCook,
                    modifier = Modifier.weight(1f),
                    enabled = !cookSuccess,
                    gradientColors = if (cookSuccess)
                        listOf(SuccessGreen, LunchGreen)
                    else
                        listOf(AccentOrange, AccentAmber)
                )
                ShuffleButton(
                    onClick = onShuffle,
                    isLoading = isLoading,
                    modifier = Modifier
                )
            }
        } else {
            GlassButton(
                text = "Shuffle Anyway",
                onClick = onShuffle,
                modifier = Modifier.fillMaxWidth(),
                icon = { Icon(Icons.Default.Refresh, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp)) }
            )
        }
    }
}

@Composable
private fun ShuffleButton(
    onClick: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier
) {
    val rotation by rememberInfiniteTransition(label = "spin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(800)),
        label = "spin"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(GlassWhite12)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Shuffle",
            tint = TextPrimary,
            modifier = Modifier
                .size(24.dp)
                .then(if (isLoading) Modifier.rotate(rotation) else Modifier)
        )
    }
}

@Composable
private fun PreferenceBar(preference: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Preference",
            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(5) { index ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (index < preference) AccentOrange
                            else Color.White.copy(alpha = 0.15f)
                        )
                )
            }
        }
        Text(
            text = "$preference/5",
            style = MaterialTheme.typography.labelSmall.copy(color = AccentOrange)
        )
    }
}

@Composable
private fun EmptyStateCard(
    emoji: String,
    title: String,
    subtitle: String,
    actionText: String,
    onAction: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 48.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            )
            Spacer(Modifier.height(24.dp))
            GradientButton(
                text = actionText,
                onClick = onAction,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun MealType.accentColor() = when (this) {
    MealType.BREAKFAST -> BreakfastYellow
    MealType.LUNCH -> LunchGreen
    MealType.DINNER -> DinnerPurple
}

private fun MealType.accentColorLight() = when (this) {
    MealType.BREAKFAST -> AccentAmber
    MealType.LUNCH -> SuccessGreen
    MealType.DINNER -> Color(0xFFBB93FF)
}
