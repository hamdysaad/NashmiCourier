package com.mnasat.nashmi.courier.presentation.base

import timber.log.Timber

class EventLiveDataSingle private constructor() {

    var isForeGround = false

    init {
        registerObservers()
    }

    //on foreground state
    fun registerObservers() {
        Timber.i("App Entered Foreground")
        isForeGround = true
    }

    //on background state
    fun unRegisterObservers() {
        Timber.i("App Entered Background")
        isForeGround = false
    }

    companion object {
        private var instance: EventLiveDataSingle? = null

        @Synchronized
        fun getInstance(): EventLiveDataSingle? {
            if (instance == null)
                instance = EventLiveDataSingle()

            return instance
        }
    }
}