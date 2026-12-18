package com.example.shooting

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

// Logcat 필터용 태그
const val TAG = "Shooting"

// 비행기 세로 위치
const val PLAYER_Y = 0.85f
// 비행기 반지름, 화면 너비 비율
const val PLAYER_RADIUS = 0.056f
// 적 크기, 화면 비율
const val ENEMY_WIDTH = 0.14f
const val ENEMY_HEIGHT = 0.065f

@Composable
fun GameScreen() {
    // 비행기 x 위치, 화면 너비 비율
    var playerX by remember { mutableStateOf(0.5f) }
    // 경과 시간, 배경 스크롤용
    var time by remember { mutableStateOf(0f) }
    // 적 이동 속도, 1초에 화면 높이의 25%
    var speed by remember { mutableStateOf(0.25f) }
    // 적 생성 간격, 밀리초
    var spawnInterval by remember { mutableStateOf(800L) }
    // 총알 속도, 1초에 화면 높이의 120%
    var bulletSpeed by remember { mutableStateOf(1.2f) }
    // 총알 발사 간격, 밀리초
    var fireInterval by remember { mutableStateOf(150L) }
    // 화면에 있는 적 목록
    val enemies = remember { mutableListOf<Enemy>() }
    // 화면에 있는 총알 목록
    val bullets = remember { mutableListOf<Bullet>() }
    // 플레이어 체력
    var playerHp by remember { mutableStateOf(3) }
    // 게임 오버 여부
    var isGameOver by remember { mutableStateOf(false) }

    // 처치한 적 수
    var kills by remember { mutableStateOf(0) }

    // 게임 루프, 게임 오버나 일시정지 시 취소
    LaunchedEffect(isGameOver, isPaused) {
        if (isGameOver || isPaused) return@LaunchedEffect
        Log.d(TAG, "[게임 루프] 시작")
        try {
            while (true) {
                // 약 60프레임 간격 대기
                delay(32)

                // 적 이동
                for (enemy in enemies) {
                    enemy.y += speed * 0.016f
                }
                // 총알 이동
                for (bullet in bullets) {
                    bullet.y -= bulletSpeed * 0.016f
                }

                // 총알과 적 충돌 검사
                for (bullet in bullets) {
                    for (enemy in enemies) {
                        val insideX = bullet.x > enemy.x - ENEMY_WIDTH / 2f && bullet.x < enemy.x + ENEMY_WIDTH / 2f
                        val insideY = bullet.y > enemy.y && bullet.y < enemy.y + ENEMY_HEIGHT
                        if (enemy.hp > 0 && insideX && insideY) {
                            // 생명값 1 감소
                            enemy.hp -= 1
                            bullet.hit = true

                            // 생명값 0이면 처치 수 증가
                            if (enemy.hp == 0) kills += 1
                            // 총알 하나는 적 하나만 맞힘
                            break
                        }
                    }
                }

                // 적과 플레이어 충돌 검사
                for (enemy in enemies) {
                    val hitX = enemy.x > playerX - ENEMY_WIDTH / 2f - PLAYER_RADIUS && enemy.x < playerX + ENEMY_WIDTH / 2f + PLAYER_RADIUS
                    val hitY = enemy.y + ENEMY_HEIGHT > PLAYER_Y - 0.03f && enemy.y < PLAYER_Y + 0.03f
                    if (enemy.hp > 0 && hitX && hitY) {
                        // 부딪힌 적 제거, 플레이어 체력 1 감소
                        enemy.hp = 0
                        playerHp -= 1
                        Log.d(TAG, "[게임 루프] 플레이어 피격, 남은 체력 $playerHp")
                        // 체력 0이면 게임 오버
                        if (playerHp <= 0) {
                            isGameOver = true
                            Log.d(TAG, "[게임 루프] 게임 오버")
                        }
                    }
                }

                // 맞힌 총알, 화면 위로 나간 총알 삭제
                bullets.removeAll { it.hit || it.y < -0.05f }
                // 생명값이 0인 적, 화면 아래로 나간 적 삭제
                enemies.removeAll { it.hp <= 0 || it.y > 1f }

                // 경과 시간 증가
                time += 0.016f
            }
        } finally {
            // 코루틴 취소 시 로그 출력
            Log.d(TAG, "[게임 루프] 취소됨")
        }
    }

    // 적 생성, 게임 오버나 일시정지 시 취소
    LaunchedEffect(isGameOver, isPaused) {
        if (isGameOver || isPaused) return@LaunchedEffect
        Log.d(TAG, "[적 생성] 시작")
        try {
            while (true) {
                // 생성 간격 대기
                delay(spawnInterval)
                // 가로 위치 랜덤, 화면 양 끝 7%는 제외
                val randomX = 0.07f + Random.nextFloat() * 0.86f
                // 생명값 1~3 중 랜덤
                val randomHp = (1..3).random()
                // 화면 위쪽 밖에서 한 마리 생성
                enemies.add(Enemy(randomX, -0.1f, randomHp))
                // Log.d(TAG, "[적 생성] 생성, 생명값 $randomHp, 현재 적 ${enemies.size}마리")
            }
        } finally {
            // 코루틴 취소 시 로그 출력
            Log.d(TAG, "[적 생성] 취소됨")
        }
    }

    // 총알 발사, 게임 오버나 일시정지 시 취소
    LaunchedEffect(isGameOver, isPaused) {
        if (isGameOver || isPaused) return@LaunchedEffect
        Log.d(TAG, "[총알 발사] 시작")
        try {
            while (true) {
                // 발사 간격 대기
                delay(fireInterval)
                // 비행기 앞쪽에서 한 발 생성
                bullets.add(Bullet(playerX, PLAYER_Y - 0.04f))
            }
        } finally {
            // 코루틴 취소 시 로그 출력
            Log.d(TAG, "[총알 발사] 취소됨")
        }
    }

    // 게임 오버 후 결과 화면 전환
    LaunchedEffect(isGameOver) {
        if (!isGameOver) return@LaunchedEffect
        Log.d(TAG, "[결과 화면 전환] 시작")
        // GAME OVER 글자 표시 시간
        delay(1500)
        Log.d(TAG, "[결과 화면 전환] 정상 종료")
        // 결과 저장 후 결과 화면으로 전환
        lastKills = kills
        lastTime = time.toInt()
        screen = Screen.RESULT
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    // 드래그 입력
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        // 게임 오버, 일시정지 중 이동 금지
                        if (!isGameOver && !isPaused) {
                            // 드래그 거리를 화면 비율로 변환해 이동, 화면 밖 이동 방지
                            playerX = (playerX + dragAmount.x / size.width).coerceIn(PLAYER_RADIUS, 1f - PLAYER_RADIUS)
                        }
                    }
                }
        ) {
            // 기준 크기, 화면 너비의 1/5
            val laneWidth = size.width / 5f
            // 비행기 픽셀 위치와 크기
            val x = playerX * size.width
            val y = PLAYER_Y * size.height
            val radius = PLAYER_RADIUS * size.width

            // 배경
            drawRect(Color(0xFF05050F))

            // 아래로 흐르는 가로줄
            val gap = laneWidth * 0.6f
            var lineY = (time * size.height * 0.12f) % gap - gap
            while (lineY < size.height) {
                drawLine(Color(0x2200FFFF), Offset(0f, lineY), Offset(size.width, lineY), strokeWidth = 2f)
                lineY += gap
            }

            // 세로 격자선
            for (i in 1..4) {
                drawLine(Color(0x2200FFFF), Offset(laneWidth * i, 0f), Offset(laneWidth * i, size.height), strokeWidth = 2f)
            }

            // 적 픽셀 크기
            val enemyW = ENEMY_WIDTH * size.width
            val enemyH = ENEMY_HEIGHT * size.height

            // 적, 생명값에 따라 색 구분
            for (enemy in enemies) {
                val color = when (enemy.hp) {
                    3 -> Color(0xFFFF2BD6)
                    2 -> Color(0xFFFF8A00)
                    else -> Color(0xFFFFF35C)
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(enemy.x * size.width - enemyW / 2f, enemy.y * size.height),
                    size = Size(enemyW, enemyH),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }

            // 총알
            for (bullet in bullets) {
                drawCircle(
                    color = Color(0xFF00F0FF),
                    radius = size.width * 0.012f,
                    center = Offset(bullet.x * size.width, bullet.y * size.height)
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

            // 플레이어 체력, 왼쪽 위 원 3개
            for (i in 0 until 3) {
                val hpColor = if (i < playerHp) Color(0xFFFF2B2B) else Color(0x33FFFFFF)
                drawCircle(hpColor, radius = size.width * 0.02f, center = Offset(size.width * (0.06f + i * 0.06f), size.width * 0.06f))
            }
        }

        // 게임 오버 글자
        if (isGameOver) {
            Text(
                text = "GAME OVER",
                color = Color(0xFFFF2B2B),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 일시정지 버튼, 오른쪽 위
        if (!isGameOver && !isPaused) {
            TextButton(
                onClick = {
                    isPaused = true
                    Log.d(TAG, "[일시정지] 버튼으로 일시정지")
                },
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
            ) {
                Text("II", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }

        // 일시정지 창
        if (isPaused && !isGameOver) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text("일시정지") },
                confirmButton = {
                    TextButton(onClick = {
                        isPaused = false
                        Log.d(TAG, "[일시정지] 계속")
                    }) {
                        Text("계속")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        isPaused = false
                        screen = Screen.MAIN
                    }) {
                        Text("메인 화면")
                    }
                }
            )
        }
    }
}