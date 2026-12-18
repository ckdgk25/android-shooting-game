package com.example.shooting

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 화면 종류
enum class Screen { MAIN, GAME, RESULT }

// 현재 화면, 모든 화면에서 사용
var screen by mutableStateOf(Screen.MAIN)
// 마지막 판 처치 수
var lastKills by mutableStateOf(0)
// 마지막 판 생존 시간, 초
var lastTime by mutableStateOf(0)
// 일시정지 여부, 앱이 뒤로 갈 때도 사용
var isPaused by mutableStateOf(false)

// 앱 전체 화면 관리
@Composable
fun ShootingApp() {
    when (screen) {
        Screen.MAIN -> MainScreen()
        Screen.GAME -> GameScreen()
        Screen.RESULT -> ResultScreen()
    }
}

// 메인 화면
@Composable
fun MainScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 비행기 그림
        Image(
            painter = painterResource(R.drawable.ship_f),
            contentDescription = "비행기",
            modifier = Modifier.size(120.dp)
        )
        Spacer(Modifier.height(24.dp))
        Text("SHOOTING", color = Color(0xFF00F0FF), fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text("화면을 좌우로 끌어서 이동", color = Color.White, fontSize = 16.sp)
        Spacer(Modifier.height(40.dp))
        Button(onClick = {
            isPaused = false
            screen = Screen.GAME
        }) {
            Text("시작", fontSize = 20.sp)
        }
    }
}

// 결과 화면
@Composable
fun ResultScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("GAME OVER", color = Color(0xFFFF2B2B), fontSize = 44.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Text("처치한 적 ${lastKills}마리", color = Color.White, fontSize = 20.sp)
        Text("생존 시간 ${lastTime}초", color = Color.White, fontSize = 20.sp)
        Spacer(Modifier.height(40.dp))
        Button(onClick = {
            isPaused = false
            screen = Screen.GAME
        }) {
            Text("다시 하기", fontSize = 18.sp)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { screen = Screen.MAIN }) {
            Text("메인 화면", color = Color.White, fontSize = 18.sp)
        }
    }
}