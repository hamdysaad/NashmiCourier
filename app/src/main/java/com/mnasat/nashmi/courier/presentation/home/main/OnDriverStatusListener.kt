package com.mnasat.nashmi.courier.presentation.home.main

import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState

interface OnDriverStatusListener {
    fun onDriverStatusChang(driverStatus: DriverStatusUiState.DriverStatus?)
}