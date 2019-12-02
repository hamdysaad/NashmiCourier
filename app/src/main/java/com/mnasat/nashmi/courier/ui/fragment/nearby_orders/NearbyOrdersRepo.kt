package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.list_queue.RequestListQueueModel
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.ORDER_LIST_QUEUE
import com.mnasat.nashmi.courier.socket.RECEIVE_LIST_QUEUE
import com.mnasat.nashmi.courier.socket.REMOVE_ORDER_FROM_LIST_QUEUE
import com.mnasat.nashmi.courier.utilis.REMOVED_ORDER_ID_FROM_LIST_QUEUE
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


    private var _itemRemovedLiveData: MutableLiveData<Boolean> = MutableLiveData()
    var itemRemovedLiveData: LiveData<Boolean> = _itemRemovedLiveData
    fun removeOrderFromListQueue() {
        mSocketService?.subscribe(REMOVE_ORDER_FROM_LIST_QUEUE, HubEventListener {
            val removedListQueueJsonArray = it!!.arguments[0].asJsonObject
            val orderId = removedListQueueJsonArray.get("orderId").asString
            FastSave.getInstance().saveString(REMOVED_ORDER_ID_FROM_LIST_QUEUE,orderId)
            _itemRemovedLiveData.postValue(true)
        })
    }


    private var _itemAddedLiveData: MutableLiveData<Boolean> = MutableLiveData()
    var itemAddedLiveData: LiveData<Boolean> = _itemAddedLiveData
    fun onOrderAddedToListQueue() {
        mSocketService?.subscribe(REMOVE_ORDER_FROM_LIST_QUEUE, HubEventListener {
            _itemAddedLiveData.postValue(true)
        })
    }

    interface DelegateListQueue {
        fun onReceivedListQueue(listQueueJsonString: String)
    }

}