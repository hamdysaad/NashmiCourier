package com.mnasat.nashmi.courier.presentation.models

import androidx.lifecycle.MutableLiveData

object FloatingButtonObserver {
    val isVisible = MutableLiveData<Boolean>()
    var count = 0
    val notificationCount = MutableLiveData<Int>()
}