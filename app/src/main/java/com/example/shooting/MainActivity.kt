package com.example.shooting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // statusBarsPadding(교재 5.4.1): 위쪽 상태 표시줄에 게임 화면이 가리지 않게 한다.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF05050F))
                    .statusBarsPadding()
            ) {
                GameScreen()
            }
        }
    }
}
