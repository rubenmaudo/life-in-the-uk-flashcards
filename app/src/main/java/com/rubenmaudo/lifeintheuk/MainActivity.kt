package com.rubenmaudo.lifeintheuk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rubenmaudo.lifeintheuk.ui.FlashcardAppScreen
import com.rubenmaudo.lifeintheuk.ui.FlashcardViewModel
import com.rubenmaudo.lifeintheuk.ui.theme.LifeInTheUKTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: FlashcardViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            LifeInTheUKTheme(themeMode = state.themeMode) {
                FlashcardAppScreen(viewModel = vm)
            }
        }
    }
}
