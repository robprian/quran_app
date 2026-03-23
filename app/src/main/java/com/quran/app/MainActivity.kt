package com.quran.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.quran.app.navigation.QuranNavGraph
import com.quran.app.ui.theme.QuranAppTheme
import com.quran.app.ui.theme.neu

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuranAppTheme {
                QuranApp(context = this)
            }
        }
    }
}

@Composable
fun QuranApp(context: android.content.Context) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.neu.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        QuranNavGraph(context = context)
    }
}
