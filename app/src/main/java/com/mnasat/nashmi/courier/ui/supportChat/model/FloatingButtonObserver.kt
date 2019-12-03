package com.mnasat.nashmi.courier.ui.supportChat.model

import androidx.lifecycle.MutableLiveData

object FloatingButtonObserver {
    val isVisible = MutableLiveData<Boolean>()
    var count = 0
    val notificationCount = MutableLiveData<Int>()
}