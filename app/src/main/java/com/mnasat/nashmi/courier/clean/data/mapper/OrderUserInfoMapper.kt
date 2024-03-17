package com.mnasat.nashmi.courier.clean.data.mapper

import com.example.recipient_info.RecipientInfoFragmentArgument
import com.mnasat.nashmi.courier.domain.models.responses.OrderUserInfo
import com.mnasat.nashmi.courier.presentation.models.OrderModel

object OrderUserInfoMapper {

    fun transform(model: OrderModel?) = OrderUserInfo(
        model?.id,
        model?.buyerInfo?.fullName,
        model?.buyerInfo?.phoneNumber,
        model?.buyerInfo?.profilePictureUrl,
        isUserInfoDimmed = model?.isUserInfoDimmed() ?:false
    )
}