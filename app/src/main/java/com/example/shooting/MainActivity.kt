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
import android.util.Log

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // 상태 표시줄 영역 제외
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF05050F))
                    .statusBarsPadding()
            ) {
                ShootingApp()
            }
        }
    }

    // 앱이 화면에서 사라질 때 자동 일시정지
    override fun onPause() {
        super.onPause()
        if (screen == Screen.GAME) {
            isPaused = true
            Log.d(TAG, "[일시정지] 앱 백그라운드 전환으로 일시정지")
        }
    }
}