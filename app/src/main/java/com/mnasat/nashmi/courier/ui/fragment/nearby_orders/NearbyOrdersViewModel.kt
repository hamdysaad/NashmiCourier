package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.utilis.Parser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class NearbyOrdersViewModel : ViewModel() {
    private var myJob: Job? = null
    private val TAG = NearbyOrdersViewModel::class.java.simpleName
    private var nearbyOrdersRepo = NearbyOrdersRepo()


    fun requestListQueue(isHighestPrice: Boolean) {
        nearbyOrdersRepo.requestListQueue(isHighestPrice)
        Log.d(TAG, "List queue is requested")
    }

    private var _nearbyOrdersLiveData: MutableLiveData<ArrayList<Response>> = MutableLiveData()
    var nearbyOrdersLiveData: LiveData<ArrayList<Response>> = _nearbyOrdersLiveData

    fun getListQueue() {
        nearbyOrdersRepo.receiveListQueue(object : NearbyOrdersRepo.DelegateListQueue {
            override fun onReceivedListQueue(listQueueJsonString: String) {
                myJob = CoroutineScope(Dispatchers.IO).launch(Dispatchers.IO) {
                    _nearbyOrdersLiveData.postValue(Parser.getOrdersListQueueFromJson(listQueueJsonString))
                }
            }
        })
    }

    var itemRemovedLiveData: LiveData<Boolean> = nearbyOrdersRepo.itemRemovedLiveData
    fun listenToOrderRemovedFromQueue() {
        nearbyOrdersRepo.removeOrderFromListQueue()
    }


    var itemAddedLiveData: LiveData<Boolean> = nearbyOrdersRepo.itemAddedLiveData
    fun listenToOrderAddedToLisrQueue() {
        nearbyOrdersRepo.onOrderAddedToListQueue()
    }

    fun indexOfRemovedOrder(ordersList: ArrayList<Response>, orderId: String): Int {
        for (i in 0 until ordersList.size) {
            return if (ordersList[i].order.id == orderId)
                i
            else -1
        }
        return -1
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }
}