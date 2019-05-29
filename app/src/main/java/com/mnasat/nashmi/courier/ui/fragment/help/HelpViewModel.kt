package com.mnasat.nashmi.courier.ui.fragment.help

import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class HelpViewModel : ViewModel() {
    private var myJob: Job? = null
    private var helpRepo = HelpRepo()

    fun sendComplain(complainsModel: ComplainsModel){
        myJob = CoroutineScope(Dispatchers.IO).launch {
            val result = helpRepo.sendComplain(complainsModel, object : ResponseListener{
                override fun onSuccess(response: Response<*>) {


                }

                override fun onFailure(response: Response<*>) {

                }

                override fun onFailure() {

                }

            })

        }
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }
}