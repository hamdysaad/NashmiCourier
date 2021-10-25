package com.mnasat.nashmi.courier.clean.data.mapper

import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsRes
import com.mnasat.nashmi.courier.domain.models.responses.OrderPaymentInfo
import com.mnasat.nashmi.courier.presentation.models.OrderModel

object OrderPaymentInfoMapper {

    fun transform(type: OrderModel?): OrderPaymentInfo {
        return OrderPaymentInfo(
            paymentMethod = type?.paymentType,
            orderType = type?.orderType,
            deliverFee = type?.deliveryFeeR?.toFloat(),
            isPaid = type?.isPaid ?: false,
            orderTotal = type?.priceR?.toFloat(),
            orderVouture = null,
            estimatingOrderPrice = type?.estimatingOrderPrice
        )
    }
}