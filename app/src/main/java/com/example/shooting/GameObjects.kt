package com.example.shooting

// 적 한 마리
// x: 가로 중심 위치, 화면 너비 비율
// y: 위쪽 끝 위치, 화면 높이 비율 (0은 맨 위, 1은 맨 아래)
// hp: 생명값 1~3
class Enemy(var x: Float, var y: Float, var hp: Int)

// 총알 한 발
// x, y: 중심 위치, 화면 비율
// hit: 적과 충돌 여부
class Bullet(var x: Float, var y: Float) {
    var hit = false
}

// 배경 별 하나
// x, y: 처음 위치, 화면 비율
// big: 큰 별 여부, 큰 별이 더 빠르게 흐름
class Star(val x: Float, val y: Float, val big: Boolean)

// 명중 이펙트 하나
// x, y: 중심 위치, 화면 비율
// life: 남은 밝기, 1에서 시작해 0이 되면 삭제
// big: 처치 이펙트 여부
class Effect(var x: Float, var y: Float, var life: Float, val big: Boolean)
