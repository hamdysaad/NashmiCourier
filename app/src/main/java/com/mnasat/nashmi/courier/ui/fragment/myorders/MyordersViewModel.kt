package com.mnasat.nashmi.courier.ui.fragment.myorders

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.mnasat.nashmi.courier.model.my_orders.Item
import com.mnasat.nashmi.courier.model.my_orders.MyOrdersResponse
import kotlinx.coroutines.flow.Flow

class MyOrdersViewModel : ViewModel() {

    private var myOrdersRepo = MyOrdersRepo().instance

    val pageBaseReq = MutableLiveData<Int>()

    fun getMyOrdersList(): Flow<PagingData<Item>> {
        return myOrdersRepo?.getOrderList()!!.cachedIn(viewModelScope)
    }

    override fun onCleared() {
        super.onCleared()
    }
}