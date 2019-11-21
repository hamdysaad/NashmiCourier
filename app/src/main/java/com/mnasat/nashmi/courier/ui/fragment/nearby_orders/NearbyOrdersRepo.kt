package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.ORDER_LIST_QUEUE
import com.mnasat.nashmi.courier.socket.RECEIVE_LIST_QUEUE
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener


class NearbyOrdersRepo {
    val TAG = NearbyOrdersRepo::class.java.simpleName
    val mSocketService = SocketService.instance

    fun requestListQueue(isHighestPrice: Boolean) {
        mSocketService?.sendMessage(ORDER_LIST_QUEUE, isHighestPrice)
        Log.d(TAG,"List queue is requested")
    }


    fun receiveListQueue(delegateListQueue: DelegateListQueue){
        mSocketService?.subscribe(RECEIVE_LIST_QUEUE, HubEventListener {
            val listQueueJsonArray = it!!.arguments[0].asJsonArray
            delegateListQueue.onReceivedListQueue(listQueueJsonArray.toString())
            Log.d(TAG,it.toString())
        })
    }

    interface DelegateListQueue{
        fun onReceivedListQueue(listQueueJsonString: String)
    }

}