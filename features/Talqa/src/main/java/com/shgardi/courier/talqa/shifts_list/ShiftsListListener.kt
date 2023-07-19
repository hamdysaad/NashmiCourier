package com.shgardi.courier.talqa.shifts_list

interface ShiftsListListener {
    fun onPressBack()
    fun onShiftClicked(shiftId: Int)
    fun onFromClick()
    fun onToClick()
}