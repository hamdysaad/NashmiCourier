package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.content.Context
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.fcm_token_update.FcmModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.BaseResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.DriverStatusResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PickupLocationViewModel : ViewModel(){

    val getDriverStatus = MutableLiveData<String>()
    val getDriverMessage = MutableLiveData<String>()
    var isOnline  = MutableLiveData<Boolean>()

    fun getDriverStatus(){

        val call: Call<DriverStatusResponse> = ApiManager().networkInterface.getDriverStatus()
        call.enqueue(object : Callback<DriverStatusResponse> {
            override fun onFailure(call: Call<DriverStatusResponse>, t: Throwable) {
                t.printStackTrace()
                getDriverMessage.value=t.toString()

            }
            override fun onResponse(call: Call<DriverStatusResponse>, response: Response<DriverStatusResponse>) {

                //https status error
                if (!response.isSuccessful) {
                    getDriverMessage.value = response.code().toString() + " " + response.message()
                    return
                }
                //parse response
                val driverStatusResponse: DriverStatusResponse = response.body()!!
                getDriverStatus.value = driverStatusResponse.status
                getDriverMessage.value = driverStatusResponse.message
                isOnline.value = driverStatusResponse.response.isOnline
            }
        })

    }


    val driverStatus = MutableLiveData<String>()
    val driverMessage = MutableLiveData<String>()

    fun changeDriverStatus(driverStatusModel: ChangeDriverStatusModel){

        val call: Call<DriverStatusResponse> = ApiManager().networkInterface.postDriverStatus(driverStatusModel)
        call.enqueue(object : Callback<DriverStatusResponse> {
            override fun onFailure(call: Call<DriverStatusResponse>, t: Throwable) {
                t.printStackTrace()
                driverStatus.value=t.toString()

            }
            override fun onResponse(call: Call<DriverStatusResponse>, response: Response<DriverStatusResponse>) {

                //https status error
                if (!response.isSuccessful) {

                    driverMessage.value = response.message()
                    return
                }
                //parse response
                val driverStatusResponse: DriverStatusResponse = response.body()!!
                driverStatus.value = driverStatusResponse.status
                driverMessage.value = driverStatusResponse.message
            }
        })

    }




    val fcmTokenStatus = MutableLiveData<String>()

    fun updateFcmToken(fcmModel:  FcmModel){

        val call: Call<BaseResponse> = ApiManager().networkInterface.updateFcmToken(fcmModel)
        call.enqueue(object : Callback<BaseResponse> {
            override fun onFailure(call: Call<BaseResponse>, t: Throwable) {
                t.printStackTrace()
                fcmTokenStatus.value=t.toString()

            }
            override fun onResponse(call: Call<BaseResponse>, response: Response<BaseResponse>) {

                //https status error
                if (!response.isSuccessful) {
                    return
                }
                //parse response
                val fcmStatusResponse: BaseResponse = response.body()!!
                fcmTokenStatus.value = fcmStatusResponse.status

            }
        })

    }

}
