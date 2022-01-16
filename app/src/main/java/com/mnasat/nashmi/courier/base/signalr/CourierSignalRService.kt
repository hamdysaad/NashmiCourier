package com.mnasat.nashmi.courier.base.signalr

import base.shgardi.basestructure.base.utiles.signalr.SignalRService
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.base.signalr.extenstions.initialListener
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import timber.log.Timber

open class CourierSignalRService : SignalRService(), KoinComponent {


    var onSocketErrorHandler: ((JsonObject) -> Unit)? = null
    var soketError: JsonObject? = null
    val receivedOrder by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
    val storePickupConfirmation by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val StoreNotConfirmedPickup by lazy {
        MutableSharedFlow<JsonObject?>(
                0,
                extraBufferCapacity = 10
        )
    }
    val orderStatusUpdated by lazy {
        MutableSharedFlow<Resource<OrderModel?>>(
                0,
                extraBufferCapacity = 10
        )
    }
    val orderHitMap by lazy { PublishSubject.create<JsonObject?>() }
    val orderDecline by lazy { PublishSubject.create<JsonObject?>() }
    val isCourierSuspended by lazy { MutableSharedFlow<IsCourierSuspended?>(0, extraBufferCapacity = 10) }
    val orderDismissed by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderedCanceled by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val driverChanged by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val storeOrderCanceled by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderDropOffUpdated by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val invoiceIssued by lazy {
        MutableSharedFlow<Resource<JsonObject?>>(
                0,
                extraBufferCapacity = 10
        )
    }
    val invoiceIssuedUpdated by lazy { PublishSubject.create<JsonObject?>() }
    val closeOrderBySystem by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderReassignedBySupport by lazy { PublishSubject.create<JsonObject?>() }
    val receiveListQueue by lazy { PublishSubject.create<JsonObject?>() }
    val removeOrderFromListQueue by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val itemAddedToListQueue by lazy { MutableSharedFlow<JsonObject?>(0, extraBufferCapacity = 10) }
    val addToOrderQueue by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
    val addToHitMap by lazy {
        MutableSharedFlow<MutableMap<String, LatLng>?>(
                0,
                extraBufferCapacity = 10
        )
    }
    val driverAcceptedOrder by lazy {
        MutableSharedFlow<Resource<Boolean?>>(
                0,
                extraBufferCapacity = 10
        )
    }
    val userOrderDeliveredConfirmation by lazy {
        MutableSharedFlow<JsonObject?>(
                0,
                extraBufferCapacity = 10
        )
    }

    val userOrderPaymentTypeUpdated by lazy {
        MutableSharedFlow<JsonObject?>(
                0,
                extraBufferCapacity = 10
        )
    }

    val userOrderPaidConfirmation by lazy {
        MutableSharedFlow<JsonObject?>(
                0,
                extraBufferCapacity = 10
        )
    }

//    init {
//       initOnLogin()
//    }
//
//    private fun initOnLogin() {
//        auth.authDataLD.observeForever {
//            reconnect()
//        }
//    }


    override fun openSocket(count: Int, onError: (() -> Unit)?, onConnected: (() -> Unit)?) {
        Timber.e("openSocket count : $count")
        Timber.e("openSocket auth.isLoggedIn().not() : ${auth.isLoggedIn().not()}")

        super.openSocket(count, onError, onConnected)
    }

    override fun reconnect() {
        Timber.e("reconnect")
        super.reconnect()
    }


    override fun invokeMethod(event: String, parameters: Any, onSuccess: () -> Unit, onError: (String?) -> Unit) {
        Timber.e("invokeMethod event : $event")
        super.invokeMethod(event, parameters, onSuccess, onError)
    }

    override fun onExceptionConnection(it: Exception?, count: Int, onError: (() -> Unit)?, onConnected: (() -> Unit)?) {
        Timber.e("onExceptionConnection count : $count")

        if (count > 10) {
            refreshToken(
                    onSuccess = {
                        CoroutineScope(Dispatchers.IO).launch { openSocket(count + 1, onError, onConnected) }
                    },
                    onFailed = {
                        CoroutineScope(Dispatchers.IO).launch { openSocket(count + 1, onError, onConnected) }
                    }
            )
            return
        }

        super.onExceptionConnection(it, count, onError, onConnected)
    }

    override fun stopSocket() {
        Timber.e("stopSocket")
        super.stopSocket()
    }

    companion object {
        val connected = SingleLiveEvent<Boolean>()
        private var instance: CourierSignalRService? = null
        var connectionId: String = ""

        //start service from any activity
        @Synchronized
        fun getInstance(): CourierSignalRService? {
            if (instance == null) {
                Timber.e("getInstance")
                instance = CourierSignalRService()
                instance?.connectToSocket()
            }
            return instance
        }

    }

    override fun listenMethods() {
        super.listenMethods()
        initialListener()
    }

}
