package com.taha.cinescout.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.taha.cinescout.ui.components.CosmicBackgroundV2
import com.taha.cinescout.ui.theme.CineScoutTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CineScoutTheme {
                CosmicBackgroundV2(modifier = Modifier.fillMaxSize()) {

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Transparent
                    ) {
                        CineScoutApp()
                    }
                }
            }
        }
    }
}
