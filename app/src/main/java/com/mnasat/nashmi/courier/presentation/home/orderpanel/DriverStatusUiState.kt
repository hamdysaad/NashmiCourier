package com.mnasat.nashmi.courier.presentation.home.orderpanel

data class DriverStatusUiState(
    val isOn: Boolean = false,
    val isActive: Boolean = false,
    val isSuspended: Boolean = false,
    val isTempSuspended: Boolean = false,
    val suspensionTime: Long = 0,
    val reason: String = ""
) {

    fun canFetchOrdered(): Boolean {
        return isOn && isActive && isSuspended.not()
    }
}
