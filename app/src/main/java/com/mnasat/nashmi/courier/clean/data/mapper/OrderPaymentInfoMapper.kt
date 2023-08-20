package com.mnasat.nashmi.courier.clean.data.mapper

import com.mnasat.nashmi.courier.domain.models.responses.OrderPaymentInfo
import com.mnasat.nashmi.courier.presentation.home.runningorders.DeliveryType
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus

object OrderPaymentInfoMapper {

    fun transform(type: OrderModel?): OrderPaymentInfo {
        return OrderPaymentInfo(
            paymentMethod = type?.paymentType,
            orderType = type?.orderType,
            userTips = type?.extraFee?.toFloat() ?: 0f,
            deliverFee = type?.deliveryFeeR?.toFloat(),
            isPaid = type?.isPaid ?: false,
            orderTotal = type?.priceR?.toFloat(),
            cashFromCustomer = type?.cashFromCustomer,
            cashToStore = type?.cashToStore,
            estimatingOrderPrice = type?.estimatingOrderPrice,
            isOrderRunning = type?.orderStatus != OrderStatus.SUBMITTED,
            deliveryType = DeliveryType.ByShgardi.value,
            storeExtraFee = type?.extraStoreFee ?: 0.0
        )
    }
}