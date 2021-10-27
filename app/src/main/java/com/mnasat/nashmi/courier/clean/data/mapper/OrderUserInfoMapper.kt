package com.mnasat.nashmi.courier.clean.data.mapper

import com.mnasat.nashmi.courier.clean.domain.entities.OrderUserInfo
import com.mnasat.nashmi.courier.presentation.models.OrderModel

object OrderUserInfoMapper {

    fun transform(model: OrderModel?) = OrderUserInfo(
        name = model?.buyerInfo?.fullName,
        profilePic = model?.buyerInfo?.profilePictureUrl,
        phoneNumber = model?.buyerInfo?.phoneNumber
    )
}