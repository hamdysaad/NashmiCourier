package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import android.annotation.SuppressLint
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.model.direction.Direction
import com.mnasat.nashmi.courier.model.fcm.FcmResponse
import com.mnasat.nashmi.courier.model.fcm_token_update.FcmModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.repo.remote.retrofit.dto.polygons.PolygonsResponse
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.RuntimeException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class PickupLocationViewModel(application: Application) : AndroidViewModel(application)/*,ResponseListener*/ {

    val TAG = PickupLocationViewModel::class.java.simpleName
    var isOnline = MutableLiveData<Boolean>()
    var driverStatusResponseLiveData = MutableLiveData<DriverStatusResponse>()
    var pickupLocationRepo: PickupLocationRepo = PickupLocationRepo()
    var driverStatusResponse = DriverStatusResponse()
    @SuppressLint("StaticFieldLeak")
    val declineOrderResponse = MutableLiveData<JsonObject>()
    val isOrderAssigned = MutableLiveData<Boolean>()
    val socketErrorType = MutableLiveData<Int>()
    val polygonsResponse = MutableLiveData<PolygonsResponse>()
    val ordersHitMapAPIResponse = MutableLiveData<MutableMap<String, LatLng>>()
    val errorMesage = MutableLiveData<String>()

    val addedToQueueLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val removedFromQueueLiveData = MutableLiveData<String>()
    val manualAssignLiveData = MutableLiveData<Boolean>()


    init {
        pickupLocationRepo.getDriverStatus(object : ResponseListener {
            override fun onSuccess(response: Response<*>) {
                Log.d(TAG, "response.body() is DriverStatusResponse ")
                driverStatusResponse = response.body() as DriverStatusResponse
                driverStatusResponseLiveData.postValue(driverStatusResponse)
                if (driverStatusResponse.response != null)
                    isOnline.postValue(driverStatusResponse.response.isOnline)
            }

            override fun onFailure(response: Response<*>) {

            }

            override fun onFailure() {
            }

        })
    }


    val driverStatus = MutableLiveData<String>()
    val driverMessage = MutableLiveData<String>()

    fun changeDriverStatus(driverStatusModel: ChangeDriverStatusModel) {
        pickupLocationRepo.changeDriverStatus(driverStatusModel, 1, object : ResponseListener {

            override fun onSuccess(response: Response<*>) {
                driverStatusResponse = response.body() as DriverStatusResponse
                driverStatus.value = driverStatusResponse.status
                driverMessage.value = driverStatusResponse.message
                isOnline.postValue(driverStatusModel.isOnline)
            }

            override fun onFailure(response: Response<*>) {
//                driverStatusResponse = response.body() as DriverStatusResponse
                driverStatus.value = driverStatusResponse.status
                driverMessage.value = driverStatusResponse.message
            }

            override fun onFailure() {

            }

        })

    }


    val fcmTokenStatus = MutableLiveData<String>()

    fun updateFcmToken(fcmModel: FcmModel) {
        val call: Call<FcmResponse> = ApiManager().networkInterface.updateFcmToken(fcmModel)
        call.enqueue(object : Callback<FcmResponse> {
            override fun onFailure(call: Call<FcmResponse>, t: Throwable) {
                t.printStackTrace()
                fcmTokenStatus.value = t.toString()

            }

            override fun onResponse(call: Call<FcmResponse>, response: Response<FcmResponse>) {

                //https status error
                if (!response.isSuccessful) {
                    return
                }
                //parse response
                val fcmStatusResponse: FcmResponse = response.body()!!
                fcmTokenStatus.value = fcmStatusResponse.status
            }
        })

    }

    fun subscribeSocketError() {
        val eventListener = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            val errorType = infoObject!!.get("errorType").asInt
            val message = infoObject.get("message").asString
            Log.e(TAG, "errorType=$errorType")
            Log.e(TAG, "message=$message")
            if (errorType == DISALLOWED_OPERATION) {
                socketErrorType.postValue(errorType)
            }
        }
        SocketService.instance?.subscribe(SOCKET_ERROR, eventListener)
    }

    fun listenToDeclineOrder() {
        SocketService.instance?.subscribe(ORDER_DECLINED, HubEventListener {
            val statusObject: JsonObject? = it!!.arguments[0].asJsonObject
            declineOrderResponse.postValue(statusObject!!)
        })
    }


    fun listenToOrderAssigned() {
        SocketService.instance?.subscribe(DRIVER_ACCEPTED_ORDER, HubEventListener {
            val statusObject = it!!.arguments[0].asJsonObject
            isOrderAssigned.postValue(true)
            Log.d(TAG, it.toString())
        })
    }

    fun listenOnQueue() {
        SocketService.instance?.subscribe(ITEM_ADDED_TO_LIST_QUEUE, HubEventListener {
            val jsonObject: JsonObject? = it!!.arguments[0].asJsonObject
            val orderId = jsonObject!!.get("orderId").asString
            val latitude = jsonObject.get("latitude").asDouble
            val longitude = jsonObject.get("longitude").asDouble
            addedToQueueLiveData.postValue(mutableMapOf(orderId to LatLng(latitude, longitude)))
        })

        SocketService.instance?.subscribe(REMOVE_ORDER_FROM_LIST_QUEUE, HubEventListener {
            val jsonObject: JsonObject? = it!!.arguments[0].asJsonObject
            val orderId = jsonObject!!.get("orderId").asString
            removedFromQueueLiveData.postValue(orderId)

        })

        SocketService.instance?.subscribe(DRIVER_ACCEPTED_ORDER, HubEventListener {
            manualAssignLiveData.postValue(true)

        })
    }

    fun getDirectionLiveData(origin: String, destination: String, key: String): LiveData<Direction> {
        return pickupLocationRepo.getDirectionsTo(origin, destination, key)
    }

    fun getPoylineLiveData(direction: Direction): LiveData<ArrayList<String>> {
        return pickupLocationRepo.getPolyline(direction)
    }


    var isOrderDismissed = MutableLiveData<Boolean>()
    var isOrderDismissedValue = false

    fun listenToOrderDismiss() {
        SocketService.instance?.subscribe(ORDERED_DISMISSED, HubEventListener {
            FastSave.getInstance().deleteValue(ORDER_ID)
            Log.d("PickupLocationViewModel", "" + it.arguments[0])
            if (it!!.arguments[0] != null) {
                isOrderDismissedValue = true
                isOrderDismissed.postValue(isOrderDismissedValue)
            }
        })
    }


    suspend fun getAllPolygonsGeometry(): MutableLiveData<PolygonsResponse> {
        try {
            withTimeout(TIMEOUT) {
                val response = ApiManager().networkInterface.getPloygonsGeometry().await()
                if (response.isSuccessful) {
                    polygonsResponse.postValue(response.body())

                } else {
                    errorMesage.postValue(response.message())
                }
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        }

        return polygonsResponse

    }

    fun getOrdersHitMap(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val response = pickupLocationRepo.getOrdersHitMap(latitude, longitude)
            if (response.isSuccessful) {
                val ordersPoints = Parser.getListOfOrdersHitMap(response.body()!!)

                if (ordersPoints.isEmpty())
                    return@launch

                ordersHitMapAPIResponse.postValue(ordersPoints)
            }

        }
    }


    override fun onCleared() {
        super.onCleared()
        pickupLocationRepo.clearDisposables()
    }

}
