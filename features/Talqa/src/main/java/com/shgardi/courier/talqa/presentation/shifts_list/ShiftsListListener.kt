package com.shgardi.courier.talqa.presentation.shifts_list

interface ShiftsListListener {
    fun onPressBack()
    fun onShiftClicked(shiftId: Int)
    fun onFromClick()
    fun onToClick()
}