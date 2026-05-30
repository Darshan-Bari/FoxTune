package com.example.foxtune

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.foxtune.ui.navigation.FoxTuneNavHost
import com.example.foxtune.ui.theme.FoxTuneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoxTuneTheme {
                FoxTuneNavHost(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
