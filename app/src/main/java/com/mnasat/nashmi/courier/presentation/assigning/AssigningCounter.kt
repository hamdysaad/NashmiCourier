package com.mnasat.nashmi.courier.presentation.assigning

import androidx.lifecycle.MutableLiveData
import app.shgardi.generalconfig.GeneralConfigSingle
import kotlinx.coroutines.*
import javax.inject.Inject

class AssigningCounter @Inject constructor(private val  generalConfigSingle: GeneralConfigSingle) {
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

    private fun acceptTime() = generalConfigSingle.getGeneralConfigModel().getOneToOneTimerAcceptance()

}