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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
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
// 화면에 동시에 있을 수 있는 적 최대 수
const val MAX_ENEMIES = 8

@Composable
fun GameScreen() {
    // 비행기 x 위치, 화면 너비 비율
    var playerX by remember { mutableStateOf(0.5f) }
    // 경과 시간, 배경 별 이동과 생존 시간용
    var time by remember { mutableStateOf(0f) }
    // 적 이동 속도, 1초에 화면 높이의 40%
    var speed by remember { mutableStateOf(0.4f) }
    // 적 생성 간격, 밀리초
    var spawnInterval by remember { mutableStateOf(800L) }
    // 총알 속도, 1초에 화면 높이의 120%
    var bulletSpeed by remember { mutableStateOf(1.2f) }
    // 총알 발사 간격, 밀리초
    var fireInterval by remember { mutableStateOf(200L) }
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
    // 피격 테두리 밝기, 1이면 가장 진하고 0이면 안 보임
    var hitFlash by remember { mutableStateOf(0f) }
    // 화면에 있는 명중 이펙트 목록
    val effects = remember { mutableListOf<Effect>() }

    // 그림 불러오기, res/drawable 폴더의 파일
    val shipImage = ImageBitmap.imageResource(R.drawable.ship_f)
    val flameImage = ImageBitmap.imageResource(R.drawable.effect_yellow)
    val enemyImage1 = ImageBitmap.imageResource(R.drawable.enemy_a)
    val enemyImage2 = ImageBitmap.imageResource(R.drawable.enemy_c)
    val enemyImage3 = ImageBitmap.imageResource(R.drawable.enemy_d)
    val starBigImage = ImageBitmap.imageResource(R.drawable.star_small)
    val starSmallImage = ImageBitmap.imageResource(R.drawable.star_tiny)
    val hitImage = ImageBitmap.imageResource(R.drawable.star_medium)
    val killImage = ImageBitmap.imageResource(R.drawable.star_large)

    // 배경 별 40개, 처음 한 번만 랜덤 위치로 생성
    val stars = remember {
        val list = mutableListOf<Star>()
        for (i in 0 until 40) {
            list.add(Star(Random.nextFloat(), Random.nextFloat(), Random.nextBoolean()))
        }
        list
    }

    // 게임 루프, 게임 오버나 일시정지 시 취소
    LaunchedEffect(isGameOver, isPaused) {
        if (isGameOver || isPaused) return@LaunchedEffect
        Log.d(TAG, "[게임 루프] 시작")
        // 지난 프레임 시각, 밀리초
        var lastMillis = System.currentTimeMillis()
        try {
            while (true) {
                // 약 60프레임 간격 대기
                delay(16)

                // 지난 프레임부터 실제로 흐른 시간, 초
                val now = System.currentTimeMillis()
                val realDt = (now - lastMillis) / 1000f
                lastMillis = now
                // 이동에 쓸 시간, 한 번에 너무 멀리 움직여 충돌을 건너뛰지 않게 0.03초까지만
                val dt = if (realDt > 0.03f) 0.03f else realDt

                // 적 이동
                for (enemy in enemies) {
                    enemy.y += speed * dt
                }
                // 총알 이동
                for (bullet in bullets) {
                    bullet.y -= bulletSpeed * dt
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
                            // 명중 이펙트, 처치하면 적 중심에 큰 이펙트
                            if (enemy.hp == 0) {
                                effects.add(Effect(enemy.x, enemy.y + ENEMY_HEIGHT / 2f, 1f, true))
                            } else {
                                effects.add(Effect(bullet.x, bullet.y, 1f, false))
                            }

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
                        // 화면 테두리 빨갛게
                        hitFlash = 1f
                        Log.d(TAG, "[게임 루프] 플레이어 피격, 남은 체력 $playerHp")
                    }
                }

                // 처치하지 못하고 화면 아래로 빠져나간 적, 플레이어 체력 1 감소
                for (enemy in enemies) {
                    if (enemy.hp > 0 && enemy.y > 1f) {
                        enemy.hp = 0
                        playerHp -= 1
                        // 화면 테두리 빨갛게
                        hitFlash = 1f
                        Log.d(TAG, "[게임 루프] 적 통과, 남은 체력 $playerHp")
                    }
                }

                // 체력 0이면 게임 오버
                if (playerHp <= 0) {
                    isGameOver = true
                    Log.d(TAG, "[게임 루프] 게임 오버")
                }

                // 맞힌 총알, 화면 위로 나간 총알 삭제
                bullets.removeAll { it.hit || it.y < -0.05f }
                // 생명값이 0인 적, 화면 아래로 나간 적 삭제
                enemies.removeAll { it.hp <= 0 || it.y > 1f }

                // 이펙트 서서히 사라짐
                if (hitFlash > 0f) hitFlash -= 0.04f
                for (effect in effects) {
                    effect.life -= 0.08f
                }
                effects.removeAll { it.life <= 0f }

                // 경과 시간 증가, 실제로 흐른 시간만큼
                time += realDt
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
                // 적이 최대 수보다 적을 때만 생성
                if (enemies.size < MAX_ENEMIES) {
                    // 가로 위치 랜덤, 화면 양 끝 7%는 제외
                    val randomX = 0.07f + Random.nextFloat() * 0.86f
                    // 생명값 1~3 중 랜덤
                    val randomHp = (1..3).random()
                    // 화면 위쪽 밖에서 한 마리 생성
                    enemies.add(Enemy(randomX, -0.1f, randomHp))
                }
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
            // 비행기 픽셀 위치와 크기
            val x = playerX * size.width
            val y = PLAYER_Y * size.height
            val radius = PLAYER_RADIUS * size.width

            // 배경
            drawRect(Color(0xFF05050F))

            // 배경 별, time에 따라 아래로 흐름, 큰 별이 더 빠름
            for (star in stars) {
                val starSize = if (star.big) size.width * 0.035f else size.width * 0.02f
                val starSpeed = if (star.big) 0.06f else 0.03f
                val starY = (star.y + time * starSpeed) % 1f
                drawImage(
                    image = if (star.big) starBigImage else starSmallImage,
                    dstOffset = IntOffset((star.x * size.width).toInt(), (starY * size.height).toInt()),
                    dstSize = IntSize(starSize.toInt(), starSize.toInt()),
                    alpha = 0.5f
                )
            }

            // 적 픽셀 크기
            val enemyW = ENEMY_WIDTH * size.width
            val enemyH = ENEMY_HEIGHT * size.height

            // 적, 생명값에 따라 그림 구분
            for (enemy in enemies) {
                val enemyImage = when (enemy.hp) {
                    3 -> enemyImage3
                    2 -> enemyImage2
                    else -> enemyImage1
                }
                drawImage(
                    image = enemyImage,
                    dstOffset = IntOffset((enemy.x * size.width - enemyW / 2f).toInt(), (enemy.y * size.height).toInt()),
                    dstSize = IntSize(enemyW.toInt(), enemyH.toInt())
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

            // 명중 이펙트, 점점 커지면서 흐려짐
            for (effect in effects) {
                val baseSize = if (effect.big) size.width * 0.16f else size.width * 0.06f
                val effectSize = baseSize * (2f - effect.life)
                drawImage(
                    image = if (effect.big) killImage else hitImage,
                    dstOffset = IntOffset((effect.x * size.width - effectSize / 2f).toInt(), (effect.y * size.height - effectSize / 2f).toInt()),
                    dstSize = IntSize(effectSize.toInt(), effectSize.toInt()),
                    alpha = effect.life
                )
            }

            // 엔진 불꽃, 비행기 아래
            drawImage(
                image = flameImage,
                dstOffset = IntOffset((x - radius * 0.5f).toInt(), (y + radius * 0.3f).toInt()),
                dstSize = IntSize(radius.toInt(), (radius * 1.8f).toInt())
            )

            // 비행기
            drawImage(
                image = shipImage,
                dstOffset = IntOffset((x - radius * 1.3f).toInt(), (y - radius * 1.3f).toInt()),
                dstSize = IntSize((radius * 2.6f).toInt(), (radius * 2.6f).toInt())
            )

            // 플레이어 체력, 왼쪽 위 비행기 그림 3개, 잃은 체력은 흐리게
            val hpSize = size.width * 0.07f
            for (i in 0 until 3) {
                val hpAlpha = if (i < playerHp) 1f else 0.2f
                drawImage(
                    image = shipImage,
                    dstOffset = IntOffset((size.width * 0.03f + i * hpSize).toInt(), (size.width * 0.03f).toInt()),
                    dstSize = IntSize(hpSize.toInt(), hpSize.toInt()),
                    alpha = hpAlpha
                )
            }

            // 피격 시 화면 테두리, 바깥쪽일수록 진한 빨강
            if (hitFlash > 0f) {
                val border = size.width * 0.03f
                for (i in 0 until 4) {
                    val inset = border * i
                    drawRect(
                        color = Color(1f, 0.1f, 0.1f, hitFlash * (0.6f - i * 0.15f)),
                        topLeft = Offset(inset + border / 2f, inset + border / 2f),
                        size = Size(size.width - inset * 2f - border, size.height - inset * 2f - border),
                        style = Stroke(width = border)
                    )
                }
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