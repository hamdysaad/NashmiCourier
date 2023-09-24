package com.mnasat.nashmi.courier.presentation.updatelocation

import timber.log.Timber


internal object UpdateLocationLogger {
    private const val TAG = "UpdateLocationLogger"

    fun log(message: String) {
        Timber.i(message)
    }
}