package com.mnasat.nashmi.courier.presentation.orders.orders_history

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.source.repositries.MyOrdersRepo
import com.mnasat.nashmi.courier.domain.models.responses.OrderItem
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderHistoryUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.OrderHistoryItemUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*

class OrdersHistoryViewModel(private val getOrderHistoryUseCase: GetOrderHistoryUseCase) : BaseViewModel() {

    val ordersHistory = getOrderHistoryUseCase.invoke(Dispatchers.IO)

}