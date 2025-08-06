package com.mnasat.nashmi.courier.presentation.home.orderpanel

data class DriverStatusUiState(
    val isLoading: Boolean = false,
    val driverStatus: DriverStatus? = null
) {

    data class DriverStatus(
        val isOn: Boolean = false,
        var enabled : Boolean = true,
        val isActive: Boolean = false,
        val isSuspended: Boolean = false,
        var isWatchedIntro: Boolean = true,
        val isTempSuspended: Boolean = false,
        val suspensionTime: Long = 0,
        val reason: String = "",
        val hasVehicleInfo: Boolean = true,
        val isDedicatedCourier: Boolean
    ) {
        fun canFetchOrdered(): Boolean {
            return isOn && isActive && isSuspended.not()
        }
    }


    companion object {
        fun loadingState() = DriverStatusUiState(isLoading = true)
        fun driverStatus(driverStatus: DriverStatus) =
            DriverStatusUiState(driverStatus = driverStatus)
    }
}
