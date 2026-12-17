package com.example.shooting
    
// 적 한 마리
// lane: 칸 번호 0~4
// y: 세로 위치, 화면 높이 비율 (0은 맨 위, 1은 맨 아래)
// weak: 약한 적 여부
class Enemy(val lane: Int, var y: Float, val weak: Boolean)