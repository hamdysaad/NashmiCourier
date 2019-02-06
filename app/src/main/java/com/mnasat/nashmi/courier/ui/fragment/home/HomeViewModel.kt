package com.mnasat.nashmi.courier.ui.fragment.home

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.Store
import com.mnasat.nashmi.courier.repo.remote.retrofit.RetrofitClient
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.StoreAPI
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.HomeResponse
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeViewModel : ViewModel() {
    val message = MutableLiveData<String>()
    var stores = MutableLiveData<List<Store>>()


    fun loadNearestStores() {

        //prepare passed data
        val pageIndex: Int = 1
        val pageSize: Int = 10
        val latitude: Double = 31.0
        val longitude: Double = 32.0
        val langHeader: String = getAppLanguage()

        //call API
        val service: StoreAPI = RetrofitClient.instance!!.create(StoreAPI::class.java)
        val call: Call<HomeResponse> = service.loadStores(pageIndex, pageSize, latitude, longitude, langHeader)
        call.enqueue(object : Callback<HomeResponse> {
            override fun onFailure(call: Call<HomeResponse>, t: Throwable) {
                message.value = t.toString()
            }

            override fun onResponse(call: Call<HomeResponse>, response: Response<HomeResponse>) {

                //https status error
                if (!response.isSuccessful) {
                    message.value = response.code().toString() + " " + response.message()
                    return
                }

                //parse response
                val homeResponse: HomeResponse = response.body()!!
                stores.value = homeResponse.response

            }

        })

    }

}