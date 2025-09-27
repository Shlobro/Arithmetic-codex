package com.example.arithmiticpracticecodex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.arithmiticpracticecodex.ui.ArithmeticPracticeApp
import com.example.arithmiticpracticecodex.ui.theme.ArithmeticPracticeCodexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArithmeticPracticeCodexTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ArithmeticPracticeApp()
                }
            }
        }
    }
}
