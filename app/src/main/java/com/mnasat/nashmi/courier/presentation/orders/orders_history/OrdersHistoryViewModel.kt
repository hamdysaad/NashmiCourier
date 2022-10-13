package com.mnasat.nashmi.courier.presentation.orders.orders_history

import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderHistoryUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject

@HiltViewModel
class OrdersHistoryViewModel @Inject constructor(getOrderHistoryUseCase: GetOrderHistoryUseCase) :
    BaseViewModel() {

    val ordersHistory = getOrderHistoryUseCase.invoke(Dispatchers.IO)

}