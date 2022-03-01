package com.mnasat.nashmi.courier.presentation.orders.orders_history

import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderHistoryUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import kotlinx.coroutines.Dispatchers

class OrdersHistoryViewModel(getOrderHistoryUseCase: GetOrderHistoryUseCase) :
    BaseViewModel() {

    val ordersHistory = getOrderHistoryUseCase.invoke(Dispatchers.IO)

}