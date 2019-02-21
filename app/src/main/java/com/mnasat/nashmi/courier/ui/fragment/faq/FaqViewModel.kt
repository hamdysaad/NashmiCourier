package com.mnasat.nashmi.courier.ui.fragment.faq

import android.app.Activity
import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.faq.FaqResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.faq.Response
import com.mnasat.nashmi.courier.utilis.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.utilis.default

import retrofit2.Call
import retrofit2.Callback

class FaqViewModel : ViewModel() {
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    val data = MutableLiveData<List<Response>>()


    fun faqData(activity: Activity?){
        val call : Call<FaqResponse> = ApiManager().networkInterface.faq()
        call.enqueue(object : Callback<FaqResponse> {
            override fun onFailure(call: Call<FaqResponse>, t: Throwable) {
                t.printStackTrace()
                Toast.makeText(activity,activity?.getString(R.string.server_error), Toast.LENGTH_SHORT).show()
            }

            override fun onResponse(call: Call<FaqResponse>, response: retrofit2.Response<FaqResponse>) {
                //https status error
                if (!response.isSuccessful) {
                    message.value = response.code().toString() + " " + response.message()
                    return
                }

                val faq = response.body()
                state.value = faq?.status
                data.value = faq?.response
            }
        })
    }


}