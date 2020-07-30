package com.mnasat.nashmi.courier.service.signalr

import android.util.Log
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.SOCKET_URL
import com.mnasat.nashmi.courier.service.FailedMessage
import com.mnasat.nashmi.courier.service.refreshAccessToken
import com.mnasat.nashmi.courier.service.signalr.extenstions.initialListener
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import com.mnasat.nashmi.courier.utilis.ISSUE_INVOICE
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.*
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeUnit


class SignalRService {

    var mEvent = ""
    lateinit var mParameters: Any
    private var mListener: SocketInterface? = null

    private lateinit var hubConnection: com.microsoft.signalr.HubConnection

    val receivedOrder by lazy { PublishSubject.create<JsonObject>() }
    val receiveMessage by lazy { PublishSubject.create<JsonObject>() }
    val socketError by lazy { PublishSubject.create<JsonObject>() }
    val orderStatusUpdated by lazy { PublishSubject.create<JsonObject>() }
    val orderHitMap by lazy { PublishSubject.create<JsonObject>() }
    val orderDecline by lazy { PublishSubject.create<JsonObject>() }
    val orderDismissed by lazy { PublishSubject.create<String>() }
    val orderedCanceled by lazy { PublishSubject.create<Any>() }
    val storeOrderCanceled by lazy { PublishSubject.create<JsonObject>() }
    val invoiceIssued by lazy { PublishSubject.create<JsonObject>() }
    val invoiceIssuedUpdated by lazy { PublishSubject.create<JsonObject>() }
    val closeOrderBySystem by lazy { PublishSubject.create<JsonObject>() }
    val orderReassignedBySupport by lazy { PublishSubject.create<JsonObject>() }
    val receiveListQueue by lazy { PublishSubject.create<JsonObject>() }
    val removeOrderFromListQueue by lazy { PublishSubject.create<JsonObject>() }
    val itemAddedToListQueue by lazy { PublishSubject.create<JsonObject>() }
    val addToOrderQueue by lazy { PublishSubject.create<JsonObject>() }
    val addToHitMap by lazy { PublishSubject.create<JsonObject>() }
    val driverAcceptedOrder by lazy { PublishSubject.create<Boolean>() }
    val userOrderDeliveredConfirmation by lazy { PublishSubject.create<JsonObject>() }
    val userOrderPaymentTypeUpdated by lazy { PublishSubject.create<JsonObject>() }
    val userOrderPaidConfirmation by lazy { PublishSubject.create<JsonObject>() }


    companion object {

        val connected = MutableLiveData<Boolean>()
        val invoking = MediatorLiveData<Boolean>()
        val invokeStatus = MutableLiveData<String>()
        var instance: SignalRService? = null
        var connectionId: String = ""

        var mJob: Job? = Job()
        var scope: CoroutineScope? = CoroutineScope(Dispatchers.IO + mJob!!)


        //start service from any activity
        @Synchronized
        fun createInstance() {
            if (instance == null) {
                instance = SignalRService()
                scope!!.launch {
                    instance?.openSocket()
                }
            }
        }


    }


    fun setListener(listener: SocketInterface) {
        mListener = listener
    }


    fun sendMessage(event: String, parameters: Any) {
        mEvent = event
        mParameters = parameters

        invoking.postValue(true)
        FailedMessage.event = event
        FailedMessage.parameters = parameters

        try {
            if (hubConnection.connectionState == HubConnectionState.CONNECTED) {
                scope!!.launch {
                    hubConnection.invoke(event, parameters).doOnComplete {
                        Log.d("TestingSocket ", "invoke completed")

                        invoking.postValue(false)
                        Log.e(SOCKET_TAG, "invoke Successfully : $event")
                        if (mListener != null && event == ISSUE_INVOICE)
                            mListener?.onSocketInvokeSuccess()
                    }.doOnError {
                        Log.d("TestingSocket ", "invoke error")

                        if (hubConnection.connectionState != HubConnectionState.CONNECTED) {
                            invokeStatus.postValue(InvokeStatus.NOT_CONNECTED)
                            Log.d("TestingSocket ", "invoke error not connected")
                        }
                        if (it is HttpException) {
                            if ((it as HttpException).code() == 401)
                                invokeStatus.postValue(InvokeStatus.UNAUTHORIZED)
                        }
                        if (mListener != null)
                            mListener?.onSocketInvokeFailed()

                    }.blockingAwait()

                }

            } else {
                if (mListener != null)
                    mListener?.onSocketInvokeFailed()
                Log.d("TestingSocket ", "else not connected")
                invokeStatus.postValue(InvokeStatus.NOT_CONNECTED)
            }
        } catch (e: RuntimeException) {
            onInvokeError(e)
            if (hubConnection.connectionState != HubConnectionState.CONNECTED)
                invokeStatus.postValue(InvokeStatus.NOT_CONNECTED)
        }
    }

    private fun onInvokeError(e: RuntimeException) {
        if (mListener != null)
            mListener?.onSocketInvokeFailed()
        e.printStackTrace()
        Log.e(SOCKET_TAG, "invoke failed " + e.localizedMessage)

    }


    private fun sendFailedMessageIfFound() {
        if (FailedMessage.event.isEmpty()) {
            return
        }

        if (hubConnection.connectionState == HubConnectionState.CONNECTED)
            hubConnection.invoke(FailedMessage.event, FailedMessage.parameters)
        FailedMessage.clear()
    }


    internal inline fun <reified T> subscribe(event: String, callback: Action1<T>) {

        hubConnection.on(event, callback, T::class.java)
        Log.e(SOCKET_TAG, "subscribe=$event")

    }


    internal fun subscribeAction1Object(event: String, callback: Action1<Object>) {
        hubConnection.on(event, callback, Object::class.java)
        Log.e(SOCKET_TAG, "subscribe=$event")
    }


    @Synchronized
    suspend fun openSocket() {
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") == "") return

        hubConnection = HubConnectionBuilder.create(SOCKET_URL)
                .withAccessTokenProvider(Single.just(FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")))
                .shouldSkipNegotiate(true)
                .build()


//        hubConnection.keepAliveInterval = 500  // 1000 seconds
//        hubConnection.serverTimeout = 10000000      // 1000 seconds

        try {
            hubConnection.start().doOnError {
                if (it is HttpException) {
                    if ((it as HttpException).code() == 401)
                        scope?.launch {
                            refreshAccessToken()
                            openSocket()
                        }
                }
            }.doOnComplete {
                connected.postValue(true)
                observeInvoking()
                initialListener()
            }.retry(100).delay(5000, TimeUnit.MILLISECONDS).blockingAwait()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        hubConnection.onClosed {
            Log.e(SOCKET_TAG, "connection closed")
            connected.postValue(false)
            scope!!.launch {
                openSocket()
            }

        }


    }

    private fun observeInvoking() {
        if (invoking.hasActiveObservers() || invoking.hasObservers())
            return
        invoking.addSource(invokeStatus, Observer {
            Log.d("TestingSocket ", "observing invoking " + it)
            when (it) {
                InvokeStatus.NOT_CONNECTED -> {
                    scope!!.launch {
                        async { openSocket() }.await()
                        async {
                            if (hubConnection.connectionState == HubConnectionState.CONNECTED)
                                sendMessage(mEvent, mParameters)
                        }.await()
                    }
                }
                InvokeStatus.UNAUTHORIZED -> {
                    scope!!.launch {
                        async { refreshAccessToken() }.await()
                        async { openSocket() }.await()
                        async {
                            if (hubConnection.connectionState == HubConnectionState.CONNECTED)
                                sendMessage(mEvent, mParameters)
                        }.await()
                    }
                }
            }

        })
    }

    fun closeSocket() {
        try {
            if (hubConnection.connectionState == HubConnectionState.CONNECTED)
                hubConnection.stop()
        } catch (e: Exception) {

        }
    }

    interface SocketInterface {
        fun onSocketInvokeSuccess()
        fun onSocketInvokeFailed()
    }
//    class WorkManagerImpl(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {
//        override suspend fun doWork(): Result {
//            return try {
//                CoroutineScope(Dispatchers.Default).launch {
//                    async { createInstance() }.await()
//                    async { instance?.sendMessage(instance?.method!!, instance?.mParameters!!) }.await()
//
//                }
//
//
//                Result.success()
//            } catch (e: Throwable) {
//                Log.d("TestingSocketWorkManager ", "retry")
//
//                Result.retry()
//            }
//        }
//
//
//    }
//
//    val uploadWorkRequest =
//            OneTimeWorkRequestBuilder<WorkManagerImpl>()
//                    .setInitialDelay(2000, TimeUnit.MILLISECONDS)
//                    .addTag("SocketReinvoke")
//                    .build()
//
//
//    fun retryWithWorkManager() {
//        WorkManager.getInstance().enqueue(uploadWorkRequest)
//
//    }

    suspend fun <T> retryIO(
            times: Int = 5,
            initialDelay: Long = 100, // 0.1 second
            maxDelay: Long = 1000,    // 1 second
            factor: Double = 2.0,
            block: suspend () -> T): T {
        var currentDelay = initialDelay
        repeat(times - 1) {
            try {
                return block()
            } catch (e: IOException) {
                // you can log an error here and/or make a more finer-grained
                // analysis of the cause to see if retry is needed
            }
            delay(currentDelay)
            currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
        }
        return block() // last attempt
    }
}
