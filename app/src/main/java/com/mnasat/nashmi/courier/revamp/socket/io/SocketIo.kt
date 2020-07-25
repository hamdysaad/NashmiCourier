package com.mnasat.nashmi.courier.revamp.socket.io

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.Resource
import com.github.nkzawa.engineio.client.Transport
import com.github.nkzawa.socketio.client.Ack
import com.github.nkzawa.socketio.client.IO
import com.github.nkzawa.socketio.client.Manager
import com.github.nkzawa.socketio.client.Socket
import com.google.gson.Gson
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.service.signalr.enums.SocketMethodListener
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import okhttp3.OkHttpClient
import timber.log.Timber


class SocketIo private constructor(okHttpClient : OkHttpClient){


    val driverAcceptedOrder by lazy { MutableLiveData<Resource<Boolean?>>() }

    val receivedOrder by lazy { MutableLiveData<OrderModel?>() }

    val addToOrderQueue by lazy { MutableLiveData<OrderModel?>() }




    private var mSocket: Socket? = null

    init {

        try {

            // set as an option

            // set as an option
            val opts = IO.Options()
//            opts.callFactory = okHttpClient
//            opts.webSocketFactory = okHttpClient
//            opts.transports = arrayOf(WebSocket.NAME); //or Polling.NAME


            Timber.e("SOCKET_URL ${ApiUrls.SOCKET_URL}")

            //This address is the way you can connect to localhost with AVD(Android Virtual Device)
            mSocket = IO.socket("http://dev.nashmi.co/socket")
//            mSocket = IO.socket("http://chat.socket.io")

            //initSocket
//            initSocket()

        } catch (e: Exception) {
            e.printStackTrace()
            Timber.e("Failed to connect")
        }

    }



    private fun initSocket(onSuccess : (() -> Unit) ? = null, onError : (() -> Unit) ? = null) {



        // Called upon transport creation.
        mSocket?.on(Manager.EVENT_TRANSPORT){

            Timber.e("${Manager.EVENT_TRANSPORT} ${Gson().toJson(it)}")


            val transport: Transport = it[0] as Transport
            transport.on(Transport.EVENT_REQUEST_HEADERS){

                Timber.e("${Transport.EVENT_REQUEST_HEADERS} ${Gson().toJson(it)}")

//                    val headers = it[0] as MutableMap<String, List<String>>
//                    // modify request headers
//                    headers["Cookie"] = Arrays.asList("foo=1;")
            }

            transport.on(Transport.EVENT_RESPONSE_HEADERS){
                Timber.e("${Transport.EVENT_RESPONSE_HEADERS} ${Gson().toJson(it)}")
                /* val headers = it[0] as Map<String, List<String>>
                 // access response headers
                 val cookie = headers["Set-Cookie"]!![0]*/
            }
        }


        mSocket?.on(Socket.EVENT_DISCONNECT ){
            Timber.e( "${Socket.EVENT_DISCONNECT } ${Gson().toJson(it)}")
            unSubscribeMethods()
            initSocket()
        }



        //Register all the listener and callbacks here.
        mSocket?.on(Socket.EVENT_CONNECT) {
            Timber.e("Connected")
            subscribeMethods()
            onSuccess?.invoke()
        }


        mSocket?.on(Socket.EVENT_CONNECT_ERROR) {
            Timber.e("${Socket.EVENT_CONNECT_ERROR}  ${Gson().toJson(it)}")
            onError?.invoke()
        }


        mSocket?.on(Socket.EVENT_ERROR) {
            Timber.e("${Socket.EVENT_ERROR}  ${Gson().toJson(it)}")
        }


        mSocket?.on(Socket.EVENT_RECONNECTING) {
            Timber.e("${Socket.EVENT_RECONNECTING}  ${Gson().toJson(it)}")


        }



        mSocket?.connect()

    }

    private fun subscribeMethods() {


        //ADD_TO_HIT_MAP
        subscribeMethod(SocketMethodListener.RECEIVED_ORDER){

        }

        //RECEIVE_MESSAGE
        subscribeMethod(SocketMethodListener.RECEIVE_MESSAGE){

        }

        //DRIVER_ACCEPTED_ORDER
        subscribeMethod(SocketMethodListener.DRIVER_ACCEPTED_ORDER){

        }

        //CONNECTION_INFO
        subscribeMethod(SocketMethodListener.CONNECTION_INFO){

        }


        //ORDER_STATUS_UPDATED
        subscribeMethod(SocketMethodListener.ORDER_STATUS_UPDATED){

        }

        //ORDERS_HIT_MAP
        subscribeMethod(SocketMethodListener.ORDERS_HIT_MAP){

        }

        //ORDER_DECLINED
        subscribeMethod(SocketMethodListener.ORDER_DECLINED){

        }

        //ORDERED_DISMISSED
        subscribeMethod(SocketMethodListener.ORDERED_DISMISSED){

        }


      //ORDERED_CANCELED
        subscribeMethod(SocketMethodListener.ORDERED_CANCELED){

        }


        //STORE_ORDER_CANCELED
        subscribeMethod(SocketMethodListener.STORE_ORDER_CANCELED){

        }

        //INVOICE_ISSUED
        subscribeMethod(SocketMethodListener.INVOICE_ISSUED){

        }

        //INVOICE_ISSUED_UPDATED
        subscribeMethod(SocketMethodListener.INVOICE_ISSUED_UPDATED){

        }


       //ORDER_REASSIGNED_BY_SUPPORT
        subscribeMethod(SocketMethodListener.ORDER_REASSIGNED_BY_SUPPORT){

        }

        //RECEIVE_LIST_QUEUE
        subscribeMethod(SocketMethodListener.RECEIVE_LIST_QUEUE){

        }

        //REMOVE_ORDER_FROM_LIST_QUEUE
        subscribeMethod(SocketMethodListener.REMOVE_ORDER_FROM_LIST_QUEUE){

        }

        //ADD_TO_ORDER_QUEUE
        subscribeMethod(SocketMethodListener.ADD_TO_ORDER_QUEUE){
            try {
                Gson().fromJson<OrderModel>(it[0].toString(), OrderModel::class.java)?.let { orderModel ->
                    addToOrderQueue.postValue(orderModel)
                }
            } catch (ex: java.lang.Exception) {
                ex.printStackTrace()
            }
        }

        //ADD_TO_HIT_MAP
        subscribeMethod(SocketMethodListener.ADD_TO_HIT_MAP){

        }

        //USER_ORDER_DELIVERED_CONFIRMATION
        subscribeMethod(SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION){

        }


        //USER_ORDER_PAYMENT_TYPE_UPDATED
        subscribeMethod(SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION){

        }

        //USER_ORDER__PAID_CONFIRMATION
        subscribeMethod(SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION){

        }


    }


    fun subscribeMethod(event: SocketMethodListener , callback : (Array<out Any?>) -> Unit){

        mSocket?.on(event.method ){
            Timber.e("${event.method} listener ${Gson().toJson(it)}")
            callback.invoke(it)
        }
    }

    fun unSubscribeMethod(event: SocketMethodListener , callback : (Array<out Any?>) -> Unit){

        mSocket?.off(event.method ){
            Timber.e("${event.method} off ${Gson().toJson(it)}")
            callback.invoke(it)
        }
    }


    private fun unSubscribeMethods() {
        //ADD_TO_HIT_MAP
        unSubscribeMethod(SocketMethodListener.RECEIVED_ORDER){

        }

        //RECEIVE_MESSAGE
        unSubscribeMethod(SocketMethodListener.RECEIVE_MESSAGE){

        }

        //DRIVER_ACCEPTED_ORDER
        unSubscribeMethod(SocketMethodListener.DRIVER_ACCEPTED_ORDER){

        }

        //CONNECTION_INFO
        unSubscribeMethod(SocketMethodListener.CONNECTION_INFO){

        }


        //ORDER_STATUS_UPDATED
        unSubscribeMethod(SocketMethodListener.ORDER_STATUS_UPDATED){

        }

        //ORDERS_HIT_MAP
        unSubscribeMethod(SocketMethodListener.ORDERS_HIT_MAP){

        }

        //ORDER_DECLINED
        unSubscribeMethod(SocketMethodListener.ORDER_DECLINED){

        }

        //ORDERED_DISMISSED
        unSubscribeMethod(SocketMethodListener.ORDERED_DISMISSED){

        }


        //ORDERED_CANCELED
        unSubscribeMethod(SocketMethodListener.ORDERED_CANCELED){

        }


        //STORE_ORDER_CANCELED
        unSubscribeMethod(SocketMethodListener.STORE_ORDER_CANCELED){

        }

        //INVOICE_ISSUED
        unSubscribeMethod(SocketMethodListener.INVOICE_ISSUED){

        }

        //INVOICE_ISSUED_UPDATED
        unSubscribeMethod(SocketMethodListener.INVOICE_ISSUED_UPDATED){

        }


        //ORDER_REASSIGNED_BY_SUPPORT
        unSubscribeMethod(SocketMethodListener.ORDER_REASSIGNED_BY_SUPPORT){

        }

        //RECEIVE_LIST_QUEUE
        unSubscribeMethod(SocketMethodListener.RECEIVE_LIST_QUEUE){

        }

        //REMOVE_ORDER_FROM_LIST_QUEUE
        unSubscribeMethod(SocketMethodListener.REMOVE_ORDER_FROM_LIST_QUEUE){}

        //ADD_TO_ORDER_QUEUE
        unSubscribeMethod(SocketMethodListener.ADD_TO_ORDER_QUEUE){}

        //ADD_TO_HIT_MAP
        unSubscribeMethod(SocketMethodListener.ADD_TO_HIT_MAP){}

        //USER_ORDER_DELIVERED_CONFIRMATION
        unSubscribeMethod(SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION){}


        //USER_ORDER_PAYMENT_TYPE_UPDATED
        unSubscribeMethod(SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION){}

        //USER_ORDER__PAID_CONFIRMATION
        unSubscribeMethod(SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION){}
    }


    fun invokeMethod(event : String, parameters : Any, onSuccess: () -> Unit, onError: (String?) -> Unit, count: Int = 0){

        try {

            if(mSocket?.connected() == true){
                mSocket?.emit("" , parameters , object  : Ack {
                    override fun call(vararg args: Any?) {
//                        Timber.e("invoke Successfully : $event parameter : ${Gson().toJson(parameters)}")
                        Timber.e("invokeMethod ${Gson().toJson(args)}")
                        onSuccess.invoke()
                    }
                })

                return
            }

            if (count > 10) {
                onError.invoke(null)
                return
            }


            initSocket (
                    onSuccess = {
                        invokeMethod(event , parameters , onSuccess , onError , count  + 1)
                    } ,
                    onError = {
                        invokeMethod(event , parameters , onSuccess , onError , count  + 1)
                    }
            )

        } catch (e: RuntimeException) {
            e.printStackTrace()
            Timber.e("$SOCKET_TAG socket not connected : $event")

            initSocket (
                    onSuccess = {
                        invokeMethod(event , parameters , onSuccess , onError , count  + 1)
                    } ,
                    onError = {
                        invokeMethod(event , parameters , onSuccess , onError , count  + 1)
                    }
            )

        }
    }



    companion object{

        private var  instance : SocketIo? = null

        @Synchronized
        fun getInstance(okHttpClient : OkHttpClient) : SocketIo? {

            if(instance == null)
                instance = SocketIo(okHttpClient)

            return instance


        }

    }

}