package com.example.shooting

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay

// Logcat 필터용 태그
const val TAG = "Shooting"

@Composable
fun GameScreen() {
    // 비행기 x 위치, -1이면 화면 가운데
    var playerX by remember { mutableStateOf(-1f) }
    // 경과 시간, 배경 스크롤용
    var time by remember { mutableStateOf(0f) }
    // 적 이동 속도, 1초에 화면 높이의 25%
    var speed by remember { mutableStateOf(0.25f) }
    // 화면에 있는 적 목록
    val enemies = remember { mutableListOf<Enemy>() }

    // 게임 루프
    LaunchedEffect(Unit) {
        Log.d(TAG, "[게임 루프] 시작")
        try {
            while (true) {
                // 약 60프레임 간격 대기
                delay(16)
                // 적 이동
                for (enemy in enemies) {
                    enemy.y += speed * 0.016f
                }
                // 화면 아래로 나간 적 삭제
                enemies.removeAll { it.y > 1f }
                // 경과 시간 증가
                time += 0.016f
            }
        } finally {
            // 코루틴 취소 시 로그 출력
            Log.d(TAG, "[게임 루프] 취소됨")
        }
    }

    // 적 생성
    LaunchedEffect(Unit) {
        Log.d(TAG, "[적 생성] 시작")
        try {
            while (true) {
                // 생성 간격 2초
                delay(2000)
                // 약한 적 칸
                val weakLane = (0..4).random()
                // 5칸 한 줄 생성
                for (lane in 0..4) {
                    enemies.add(Enemy(lane, -0.1f, lane == weakLane))
                }
                Log.d(TAG, "[적 생성] 줄 생성, 현재 적 ${enemies.size}마리")
            }
        } finally {
            // 코루틴 취소 시 로그 출력
            Log.d(TAG, "[적 생성] 취소됨")
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // 드래그 입력
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val laneWidth = size.width / 5f
                    val radius = laneWidth * 0.28f
                    val startX = if (playerX < 0f) size.width / 2f else playerX
                    // 드래그 거리만큼 이동, 화면 밖 이동 방지
                    playerX = (startX + dragAmount.x).coerceIn(radius, size.width - radius)
                }
            }
    ) {
        // 한 칸 폭
        val laneWidth = size.width / 5f
        // 비행기 크기
        val radius = laneWidth * 0.28f
        val x = if (playerX < 0f) size.width / 2f else playerX
        // 비행기 세로 위치
        val y = size.height * 0.85f

        // 배경
        drawRect(Color(0xFF05050F))

        // 아래로 흐르는 가로줄
        val gap = laneWidth * 0.6f
        var lineY = (time * size.height * 0.12f) % gap - gap
        while (lineY < size.height) {
            drawLine(Color(0x2200FFFF), Offset(0f, lineY), Offset(size.width, lineY), strokeWidth = 2f)
            lineY += gap
        }

        // 세로 칸 구분선
        for (i in 1..4) {
            drawLine(Color(0x2200FFFF), Offset(laneWidth * i, 0f), Offset(laneWidth * i, size.height), strokeWidth = 2f)
        }

        // 적 크기
        val enemyPad = laneWidth * 0.08f
        val enemyWidth = laneWidth - enemyPad * 2
        val enemyHeight = laneWidth * 0.8f

        // 적
        for (enemy in enemies) {
            // 약한 적 초록, 일반 적 분홍
            val color = if (enemy.weak) Color(0xFF39FF14) else Color(0xFFFF2BD6)
            drawRoundRect(
                color = color,
                topLeft = Offset(enemy.lane * laneWidth + enemyPad, enemy.y * size.height),
                size = Size(enemyWidth, enemyHeight),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }

        // 비행기 빛
        drawCircle(Color(0x3300F0FF), radius = radius * 1.7f, center = Offset(x, y))

        // 비행기 몸체
        val ship = Path().apply {
            moveTo(x, y - radius * 1.2f)
            lineTo(x - radius, y + radius * 0.8f)
            lineTo(x, y + radius * 0.4f)
            lineTo(x + radius, y + radius * 0.8f)
            close()
        }
        drawPath(ship, Color(0xFF00F0FF))
    }
}