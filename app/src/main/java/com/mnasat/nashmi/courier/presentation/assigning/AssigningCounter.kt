package com.mnasat.nashmi.courier.presentation.assigning

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AssigningCounter {
    private var count: Int = acceptTime()
    val counterLD = MutableLiveData<Int>()

    init {
        startCount()
    }

    private fun startCount() {
        CoroutineScope(Dispatchers.IO).launch {
            repeat(acceptTime()) {
                delay(1000)
                count--
                AssigningLog.e("BG counter=$count")
                counterLD.postValue(count)
            }
        }
    }

    private fun acceptTime() = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0

}