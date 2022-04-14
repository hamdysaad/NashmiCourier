package com.mnasat.nashmi.courier.presentation.rate

import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.rate.OrderType
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.LastUnratedOrder
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.OrderUiState
import com.mnasat.nashmi.courier.presentation.models.OrderModel


object OrderMapper {

    fun mapLastUnratedOrderToLastUnratedOrderModel(order: LastUnratedOrder): UnratedOrderModel? {
        return if (order.userId.isNullOrEmpty()) return null
        else
            UnratedOrderModel(
                orderId = order.orderId ?: "",
                orderNumber = order.orderNumber ?: "",
                orderType = OrderType.Type.fromType(order.orderType ?: 0) ?: OrderType.Type.FOOD,
                raterUserType = UserType.DRIVER,
                user = UnratedOrderModel.User(
                    id = order.userId ?: "",
                    name = order.userName ?: "",
                    userType = UserType.USER,
                    raterUserType = UserType.DRIVER,
                    image = order.userProfilePictureUrl
                )

            )
    }

    fun mapOrderModelToUnratedOrderModel(order: OrderModel): UnratedOrderModel? {
        return if (order.buyerInfo?.id.isNullOrEmpty()) return null
        else
            with(order) {
                UnratedOrderModel(
                    orderId = id ?: "",
                    orderNumber = orderNumber ?: "",
                    orderType = OrderType.Type.fromType(orderType ?: 0) ?: OrderType.Type.FOOD,
                    raterUserType = UserType.DRIVER,
                    user = UnratedOrderModel.User(
                        id = buyerInfo?.id ?: "",
                        name = buyerInfo?.fullName ?: "",
                        userType = UserType.USER,
                        raterUserType = UserType.DRIVER,
                        image = buyerInfo?.profilePictureUrl
                    )
                )
            }
    }

    fun mapOrderStateToUnratedOrderModel(orderState: OrderUiState): UnratedOrderModel? {
        return if (orderState.orderId.isEmpty()) return null
        else
            UnratedOrderModel(
                orderId = orderState.orderId,
                orderNumber = orderState.orderNumber,
                orderType = orderState.orderType,
                raterUserType = UserType.DRIVER,
                user = UnratedOrderModel.User(
                    id = orderState.user.id,
                    userType = UserType.USER,
                    raterUserType = UserType.DRIVER,
                    name = orderState.user.name ?: "",
                    image = orderState.user.imageName
                )
            )
    }
}