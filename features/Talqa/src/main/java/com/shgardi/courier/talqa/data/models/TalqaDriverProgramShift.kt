package com.shgardi.courier.talqa.data.models

data class TalqaDriverProgramShift(
    val shiftId: Int,
    val actualAchievementInDay: Double?,
    val programShiftStatus: Int,
    val timeFrom: Long,
    val timeTo: Long,
    val isStatisticsCalculated: Boolean
)