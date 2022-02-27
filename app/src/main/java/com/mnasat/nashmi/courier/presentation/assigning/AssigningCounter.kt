package com.mnasat.nashmi.courier.presentation.assigning

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import kotlinx.coroutines.*

class AssigningCounter {
    private var count: Int = acceptTime()
    private var counterJob: Job? = null
    val counterLD = MutableLiveData<Int>()

    init {
        startCount()
    }

    private fun startCount() {
        counterJob = CoroutineScope(Dispatchers.IO).launch {
            repeat(acceptTime()) {
                delay(1000)
                count--
                AssigningLog.e("BG counter=$count")
                counterLD.postValue(count)
            }
        }
    }

    fun stopCounter() {
        counterLD.postValue(0)
        counterJob?.cancel()
    }

    private fun acceptTime() = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0

}