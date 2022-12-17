package com.mnasat.nashmi.courier.domain.usecases.orders.accept_order

import com.shgardi.socket.SocketResource

sealed class AcceptOrderState
{
    object Loading : AcceptOrderState()
    object CantGetLocation : AcceptOrderState()
    object OrderPickupNotFound : AcceptOrderState()
    object OrderNotInPickupRang : AcceptOrderState()
    object CantGetWallet : AcceptOrderState()
    object CourierBalanceLimitToAcceptOrder : AcceptOrderState()
    object OrderNotFound : AcceptOrderState()
    object Error : AcceptOrderState()
    data class AcceptOrderSuccess(val orderId : String) : AcceptOrderState()
    data class AcceptOrderError(val acceptOrderResource: SocketResource<String>) : AcceptOrderState()
}

