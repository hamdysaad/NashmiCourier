package base.shgardi.basestructure.socket

import androidx.annotation.CallSuper
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.microsoft.signalr.OnClosedCallback
import io.reactivex.Single
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton



abstract class BaseSocket {

    //    var addTOHitMapListener: ((JsonObject) -> Unit)? = null
//    var ADD_TO_ORDER_QUEUE: ((JsonObject) -> Unit)? = null
//    var BroadcastDriverLocationMobile: ((JsonObject) -> Unit)? = null
//    var CLOSE_ORDER_BY_SYSTEM: ((JsonObject) -> Unit)? = null
    var connectionInfoListener: ((Any?) -> Unit)? = null

    //    var DRIVER_ACCEPTED_ORDER: ((JsonObject) -> Unit)? = null
//    var INVOICE_ISSUED: ((JsonObject) -> Unit)? = null
//    var INVOICE_ISSUED_UPDATED: ((JsonObject) -> Unit)? = null
//    var ORDERED_CANCELED: ((JsonObject) -> Unit)? = null
//    var ORDERED_DISMISSED: ((JsonObject) -> Unit)? = null
//    var ORDERS_HIT_MAP: ((JsonObject) -> Unit)? = null
//    var ITEM_ADDED_TO_LIST_QUEUE: ((JsonObject) -> Unit)? = null
//    var ORDER_DECLINED: ((JsonObject) -> Unit)? = null
//    var ORDER_DROP_OFF_UPDATED: ((JsonObject) -> Unit)? = null
//    var ORDER_REASSIGNED_BY_SUPPORT: ((JsonObject) -> Unit)? = null
//    var ORDER_STATUS_UPDATED: ((JsonObject) -> Unit)? = null
//    var OrderRequested: ((JsonObject) -> Unit)? = null
//    var RECEIVED_ORDER: ((JsonObject) -> Unit)? = null
//    var RECEIVE_LIST_QUEUE: ((JsonObject) -> Unit)? = null
    var socketErrorListener: ((Any?) -> Unit)? = null

    //    var STORE_ORDER_CANCELED: ((JsonObject) -> Unit)? = null
//    var USER_ORDER_DELIVERED_CONFIRMATION: ((JsonObject) -> Unit)? = null
//    var USER_ORDER_PAYMENT_TYPE_UPDATED: ((JsonObject) -> Unit)? = null
//    var USER_ORDER__PAID_CONFIRMATION: ((JsonObject) -> Unit)? = null
//    var REMOVE_ORDER_FROM_LIST_QUEUE: ((JsonObject) -> Unit)? = null
    var receiveMessageListener: ((Any?) -> Unit)? = null
    var receiveSetMessageReadListener: ((Any?) -> Unit)? = null

    init {
        Timber.e("BaseSocket init")
    }

    private val methodsListeners = mutableListOf(

        SocketMethodListener.SOCKET_ERROR to { socketErrorListener },                               //all
//        SocketMethodListener.ADD_TO_HIT_MAP to {addTOHitMapListener}, // courier
//        SocketMethodListener.ADD_TO_ORDER_QUEUE to {ADD_TO_ORDER_QUEUE}, // courier
//        SocketMethodListener.BroadcastDriverLocationMobile to {BroadcastDriverLocationMobile},
//        SocketMethodListener.CLOSE_ORDER_BY_SYSTEM to {CLOSE_ORDER_BY_SYSTEM},    // all
        SocketMethodListener.CONNECTION_INFO to { connectionInfoListener },                // all
//        SocketMethodListener.DRIVER_ACCEPTED_ORDER to DRIVER_ACCEPTED_ORDER,    // all
//        SocketMethodListener.INVOICE_ISSUED to INVOICE_ISSUED,                  //all
//        SocketMethodListener.INVOICE_ISSUED_UPDATED to INVOICE_ISSUED_UPDATED,  //all
//        SocketMethodListener.ORDERED_CANCELED to ORDERED_CANCELED,              //all
//        SocketMethodListener.ORDERED_DISMISSED to ORDERED_DISMISSED,            //all
//        SocketMethodListener.ORDERS_HIT_MAP to ORDERS_HIT_MAP,                  //courier
//        SocketMethodListener.ITEM_ADDED_TO_LIST_QUEUE to ITEM_ADDED_TO_LIST_QUEUE,//courier
//        SocketMethodListener.ORDER_DECLINED to ORDER_DECLINED,                    //all
//        SocketMethodListener.ORDER_DROP_OFF_UPDATED to ORDER_DROP_OFF_UPDATED,    //all
//        SocketMethodListener.ORDER_REASSIGNED_BY_SUPPORT to ORDER_REASSIGNED_BY_SUPPORT, //all
//        SocketMethodListener.ORDER_STATUS_UPDATED to ORDER_STATUS_UPDATED,               //all
//        SocketMethodListener.OrderRequested to OrderRequested,                           //all
//        SocketMethodListener.RECEIVED_ORDER to RECEIVED_ORDER,                           //courier
//        SocketMethodListener.RECEIVE_LIST_QUEUE to RECEIVE_LIST_QUEUE,                   //courier
//        SocketMethodListener.STORE_ORDER_CANCELED to STORE_ORDER_CANCELED,               //all
//        SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION to USER_ORDER_DELIVERED_CONFIRMATION, //all
//        SocketMethodListener.USER_ORDER_PAYMENT_TYPE_UPDATED to USER_ORDER_PAYMENT_TYPE_UPDATED,     //all
//        SocketMethodListener.USER_ORDER__PAID_CONFIRMATION to USER_ORDER__PAID_CONFIRMATION,         //all
//        SocketMethodListener.REMOVE_ORDER_FROM_LIST_QUEUE to REMOVE_ORDER_FROM_LIST_QUEUE,           //all
        SocketMethodListener.RECEIVE_MESSAGE to { receiveMessageListener },                              //all
        SocketMethodListener.RECEIVE_MESSAGE_READ to { receiveSetMessageReadListener },                              //all
    )


    private var hubConnection: HubConnection? = null


    @Synchronized
    open suspend fun connect(url: String?, token: String?) {
        if (url.isNullOrEmpty()) throw InvalidSocketUrlException("invalid socket url : $url")
        if (token.isNullOrEmpty()) throw InvalidAccessTokenException("invalid access token : $token")
        try {
            hubConnection = HubConnectionBuilder.create(url)
                .withAccessTokenProvider(Single.defer { Single.just(token); })
                .shouldSkipNegotiate(true)
                .build()
            addMethodsListeners()
            Timber.e("connecting...")
            hubConnection?.start()?.blockingAwait()
            Timber.e("connected")
        } catch (ex: Exception) {
            throw ex
        }
    }

    open fun addOnSocketClosedListener(onClosedCallback: OnClosedCallback) {
        getHubConnection()?.onClosed(onClosedCallback)
    }


    protected open fun subscribe(event: String, func: () -> ((Any?) -> Unit)?) {
        Timber.e("subscribe = $event")
        getHubConnection()?.on(event, {
            Timber.e("event $event : = $it")
            func()?.invoke(it)
        }, Any::class.java)
    }


    protected open fun remove(event: String) {
        Timber.e("remove method  $event")
        getHubConnection()?.remove(event)
    }


    @CallSuper
    protected open fun addMethodsListeners() {
        val methods =  methodsListeners.map { it.first.method to it.second }.toMutableList()
        methods.addAll(getMethodsListeners())
        methods.forEach { pair ->
            subscribe(pair.first, pair.second)
        }
    }

    abstract  fun getMethodsListeners(): List<Pair<String, () -> ((Any?) -> Unit)?>>

    open fun isConnected(): Boolean {
        return getHubConnection()?.connectionState == HubConnectionState.CONNECTED
    }

    open fun stopSocket() {
        removeAllSubscription()
        hubConnection = null
    }

    open fun removeAllSubscription() {
        getMethodsListeners().forEach { remove(it.first) }
    }

    fun disConnect() {
        Timber.e("disConnect")
        removeAllSubscription()
        hubConnection = null
    }


    /*Invocation*/
    open suspend fun invoke(event: String, parameters: Any) {
        try {
            getHubConnection()!!.invoke(event, parameters)?.blockingAwait()
        } catch (ex: Exception) {
            throw ex
        }
    }

    fun getHubConnection() = hubConnection

    open fun enableTryConnection(): Boolean = true

    fun isConnecting(): Boolean {
        return getHubConnection()?.connectionState == HubConnectionState.CONNECTING
    }

    fun isDisConnected(): Boolean {
        return getHubConnection()?.connectionState == HubConnectionState.DISCONNECTED
    }
}
