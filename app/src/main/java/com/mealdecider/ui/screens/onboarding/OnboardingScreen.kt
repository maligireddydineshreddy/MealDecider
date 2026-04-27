package com.mealdecider.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mealdecider.ui.components.AppBackground
import com.mealdecider.ui.components.GlassCard
import com.mealdecider.ui.components.GradientButton
import com.mealdecider.ui.components.GradientText
import com.mealdecider.ui.theme.*

private data class OnboardingPage(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val gradientColors: List<Color>
)

private val pages = listOf(
    OnboardingPage(
        emoji = "🍽️",
        title = "Welcome to MealDecider",
        subtitle = "Stop the daily \"what should I cook?\" struggle. We've got you covered.",
        gradientColors = listOf(AccentOrange, AccentAmber)
    ),
    OnboardingPage(
        emoji = "⭐",
        title = "Rate Your Dishes",
        subtitle = "Add dishes you love and rate them. Favourites get suggested more often.",
        gradientColors = listOf(BreakfastYellow, AccentGold)
    ),
    OnboardingPage(
        emoji = "🎲",
        title = "One Tap Suggestion",
        subtitle = "Tap once to get a smart suggestion — no repeats, no overthinking.",
        gradientColors = listOf(DinnerPurple, Color(0xFFBB93FF))
    )
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    var currentPage by remember { mutableIntStateOf(0) }
    val page = pages[currentPage]

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.15f))

            // Animated emoji
            val scale by animateFloatAsState(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "emoji_scale"
            )

            AnimatedContent(
                targetState = page.emoji,
                transitionSpec = {
                    fadeIn(tween(300)) togetherWith fadeOut(tween(200))
                },
                label = "emoji"
            ) { emoji ->
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    page.gradientColors.first().copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(
                            1.dp,
                            page.gradientColors.first().copy(alpha = 0.4f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 52.sp)
                }
            }

            Spacer(Modifier.height(40.dp))

            // Page content
            AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    slideInHorizontally { it } + fadeIn() togetherWith
                    slideOutHorizontally { -it } + fadeOut()
                },
                label = "page_content"
            ) { idx ->
                val p = pages[idx]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GradientText(
                        text = p.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        gradientColors = p.gradientColors
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = p.subtitle,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 26.sp
                        )
                    )
                }
            }

            Spacer(Modifier.weight(0.3f))

            // Feature highlights on last page
            if (currentPage == pages.lastIndex) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FeatureRow(emoji = "☀️", text = "Breakfast, Lunch & Dinner suggestions")
                        FeatureRow(emoji = "🔁", text = "Repetition control — no boring repeats")
                        FeatureRow(emoji = "🔔", text = "Daily reminders at meal times")
                        FeatureRow(emoji = "📴", text = "100% offline — your data stays private")
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Page dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pages.forEachIndexed { index, _ ->
                    Box(
                        modifier = Modifier
                            .size(if (index == currentPage) 24.dp else 8.dp, 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (index == currentPage)
                                    Brush.horizontalGradient(page.gradientColors)
                                else
                                    Brush.horizontalGradient(listOf(GlassWhite16, GlassWhite16))
                            )
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // CTA button
            if (currentPage < pages.lastIndex) {
                GradientButton(
                    text = "Next",
                    onClick = { currentPage++ },
                    modifier = Modifier.fillMaxWidth(),
                    gradientColors = page.gradientColors
                )
            } else {
                GradientButton(
                    text = "Add My First Dish",
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth(),
                    gradientColors = page.gradientColors
                )
            }

            if (currentPage < pages.lastIndex) {
                TextButton(onClick = onComplete) {
                    Text("Skip", color = TextMuted)
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FeatureRow(emoji: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(emoji, fontSize = 18.sp)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
        )
    }
}
