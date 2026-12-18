package com.example.shooting

// 적 한 마리
// lane: 칸 번호 0~4
// y: 세로 위치, 화면 높이 비율 (0은 맨 위, 1은 맨 아래)
// weak: 약한 적 여부
class Enemy( var x: Float , var y: Float, var hp : Int)

// x, y: 중심 위치
// hit: 적과 충돌 여부
class Bullet(var x: Float, var y: Float) {
    var hit = false
}