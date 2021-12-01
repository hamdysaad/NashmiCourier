package com.mnasat.nashmi.courier.clean.data.mapper

import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsRes
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class OrderModelMapper{

     fun transform(type: OrderDetailsRes?): OrderModel {
        return OrderModel()
    }


}