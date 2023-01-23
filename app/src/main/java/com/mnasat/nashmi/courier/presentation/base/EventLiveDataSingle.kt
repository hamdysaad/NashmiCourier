package com.mnasat.nashmi.courier.presentation.base

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventLiveDataSingle @Inject constructor() {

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

}