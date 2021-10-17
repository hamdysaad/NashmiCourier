package com.mnasat.nashmi.courier.clean.domain.repositories

import com.mnasat.nashmi.courier.presentation.models.OrderModel

interface OrderProcessRepo {

    fun getOrderDetails(orderId: String?, callback:((OrderModel?)-> Unit)? = null)
}