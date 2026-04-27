package com.mealdecider

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mealdecider.ui.navigation.MealDeciderNavHost
import com.mealdecider.ui.theme.MealDeciderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val mealTypeOverride = intent.getStringExtra("meal_type")
        setContent {
            MealDeciderTheme {
                MealDeciderNavHost(
                    modifier = Modifier.fillMaxSize(),
                    mealTypeOverride = mealTypeOverride
                )
            }
        }
    }
}
