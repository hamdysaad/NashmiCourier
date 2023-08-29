package com.shgardi.courier.talqa.presentation.shifts_list

enum class TalqaShiftStatusEnum(val shiftState: Int) {
    SHIFT_ENDED(1),
    SHIFT_RUNNING(2),
    HAS_SHIFT(3),
    DAYS_OFF(4)
}