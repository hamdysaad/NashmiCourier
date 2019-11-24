package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.list_queue.RequestListQueueModel
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.ORDER_LIST_QUEUE
import com.mnasat.nashmi.courier.socket.RECEIVE_LIST_QUEUE
import com.mnasat.nashmi.courier.socket.REMOVE_ORDER_FROM_LIST_QUEUE
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener


class NearbyOrdersRepo {
    private val TAG = NearbyOrdersRepo::class.java.simpleName
    private val mSocketService = SocketService.instance

    fun requestListQueue(isHighestPrice: Boolean) {
        val requestListQueueModel = RequestListQueueModel()
        requestListQueueModel.setIsHighestPrice(isHighestPrice)
        mSocketService?.sendMessage(ORDER_LIST_QUEUE, requestListQueueModel)
        Log.d(TAG, "List queue is requested")
    }


    fun receiveListQueue(delegateListQueue: DelegateListQueue) {
        mSocketService?.subscribe(RECEIVE_LIST_QUEUE, HubEventListener {
            val listQueueJsonArray = it!!.arguments[0].asJsonArray
            delegateListQueue.onReceivedListQueue(listQueueJsonArray.toString())
            Log.d(TAG, it.toString())
        })
    }


    private var _itemRemovedLiveData: MutableLiveData<String> = MutableLiveData()
    var itemRemovedLiveData: LiveData<String> = _itemRemovedLiveData
    fun removeOrderFromListQueue() {
        mSocketService?.subscribe(REMOVE_ORDER_FROM_LIST_QUEUE, HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            val orderId = infoObject?.get("OrderId")?.asString
            Log.d(TAG, "item removed" + orderId)

            _itemRemovedLiveData.value = orderId
        })
    }

    interface DelegateListQueue {
        fun onReceivedListQueue(listQueueJsonString: String)
    }

}