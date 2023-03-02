package com.mnasat.nashmi.courier.presentation.home.main


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainFragmentViewModel @Inject constructor(
    private val ordersQueue: OrdersQueue,
    private val runningOrders: RunningOrders
) : ViewModel() {


    private val _startTabPos = MutableStateFlow(0)
    val startTabPos = _startTabPos.asStateFlow()

    init {
        initOrderQueue()
    }

    private fun initOrderQueue(){
        viewModelScope.launch {
            val orderQueueList = ordersQueue.getOrderQueue()
            Timber.e("initOrderQueue , orderQueueList =  $orderQueueList")
            if(orderQueueList.isEmpty()){
                val runningOrdersList = runningOrders.getRunningOrders().data ?: emptyList()
                Timber.e("initOrderQueue , runningOrdersList = $runningOrdersList")
                if(runningOrdersList.isNotEmpty())
                    setSelectedPosition(1)
            }
        }
    }

    fun setSelectedPosition(pos: Int) {
        viewModelScope.launch {
            _startTabPos.value = pos
        }
    }

    fun openRunningOrders() {
        viewModelScope.launch {
            delay(2000)
            _startTabPos.value = 1
        }
    }

}