package com.mnasat.nashmi.courier.presentation.home.containers.progress

import timber.log.Timber

internal object ProgressContainerLogger {
    private const val TAG = "ProgressContainerLogger"

    fun i(message: String) {
        Timber.i("$TAG: $message")
    }
}