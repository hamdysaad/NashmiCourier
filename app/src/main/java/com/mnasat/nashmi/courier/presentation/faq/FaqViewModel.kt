package com.mnasat.nashmi.courier.presentation.faq

import android.app.Activity
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.GetFaqResponse
import com.mnasat.nashmi.courier.domain.models.responses.FaqResponse
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.presentation.utiles.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.presentation.utiles.default
import retrofit2.Call
import retrofit2.Callback

class FaqViewModel : ViewModel() {
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    val data = MutableLiveData<List<FaqResponse>>()


    fun faqData(activity: Activity?){
        val call : Call<GetFaqResponse> = ApiManager().networkInterface.faq()
        call.enqueue(object : Callback<GetFaqResponse> {
            override fun onFailure(call: Call<GetFaqResponse>, t: Throwable) {
                t.printStackTrace()
                Toast.makeText(activity,activity?.getString(R.string.server_error), Toast.LENGTH_SHORT).show()
            }

            override fun onResponse(call: Call<GetFaqResponse>, responseGet: retrofit2.Response<GetFaqResponse>) {
                //https status error
                if (!responseGet.isSuccessful) {
                    message.value = responseGet.code().toString() + " " + responseGet.message()
                    return
                }

                val faq = responseGet.body()
                state.value = faq?.status
                data.value = faq?.faqResponse
            }
        })
    }


}