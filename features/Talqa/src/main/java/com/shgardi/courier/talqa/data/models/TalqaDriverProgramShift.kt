package com.shgardi.courier.talqa.data.models

data class TalqaDriverProgramShift(
    val shiftId: Int,
    val actualAchievementInDay: Int,
    val programShiftStatus: Int,
    val timeFrom: Long,
    val timeTo: Long
)