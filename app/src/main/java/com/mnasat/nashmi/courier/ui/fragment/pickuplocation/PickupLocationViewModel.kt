package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import android.app.Application
import android.arch.lifecycle.AndroidViewModel
import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.fcm_token_update.FcmModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.BaseResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.service.CustomLocationTestService
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PickupLocationViewModel(application: Application) : AndroidViewModel(application) {

    val getDriverStatus = MutableLiveData<String>()
    val getDriverMessage = MutableLiveData<String>()
    var isOnline  = MutableLiveData<Boolean>()
    var isError  = MutableLiveData<Boolean>()


    var pickupLocationRepo : PickupLocationRepo = PickupLocationRepo()

    var driverStatusResponse = DriverStatusResponse()
    var mLDDriverStatusResponse = MutableLiveData<DriverStatusResponse>()


    init {
        mLDDriverStatusResponse =  pickupLocationRepo.getDriverStatus()
    }


    fun getDriverStatus(){
            getDriverStatus.value = mLDDriverStatusResponse.value?.status
            getDriverMessage.value = mLDDriverStatusResponse.value?.message
            isOnline.postValue(mLDDriverStatusResponse.value?.response?.isOnline)
    }


    fun getDriverStatusError(){
        isError.postValue(pickupLocationRepo.getDriverStatusError())
    }

    val driverStatus = MutableLiveData<String>()
    val driverMessage = MutableLiveData<String>()
    var mldIsDriverStatusChanged = MutableLiveData<Boolean>()

    fun changeDriverStatus(driverStatusModel: ChangeDriverStatusModel){

//        driverStatusResponse = pickupLocationRepo.refreshToken(1,driverStatusModel)
        driverStatusResponse = pickupLocationRepo.changeDriverStatus(driverStatusModel,1)
        driverStatus.value = driverStatusResponse.status
        driverMessage.value = driverStatusResponse.message

    }

    fun isDriverStatusChanged(){
        mldIsDriverStatusChanged = pickupLocationRepo.getDriverStatusChange()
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



    var isOrderDismissed = MutableLiveData<Boolean>()
    var isOrderDismissedValue = false

    fun listenToOrderDismiss() {
        CustomLocationTestService.instance?.subscribe("DismissOrder", HubEventListener {
           /* val courierObject: JsonObject? = it!!.arguments[0].asJsonObject
//            orderDismissResponse.postValue(courierObject!!)
            Log.d("PickupLocationViewModel",""+it.arguments[0].asJsonObject)
            if (courierObject !=null){
                isOrderDismissedValue = true
                isOrderDismissed.postValue(isOrderDismissedValue)
            }*/


//            orderDismissResponse.postValue(courierObject!!)
            Log.d("PickupLocationViewModel",""+it.arguments[0])
            if (it!!.arguments[0] !=null){
                isOrderDismissedValue = true
                isOrderDismissed.postValue(isOrderDismissedValue)
            }
        })
    }


    override fun onCleared() {
        super.onCleared()
        pickupLocationRepo.clearDisposables()
    }

}
