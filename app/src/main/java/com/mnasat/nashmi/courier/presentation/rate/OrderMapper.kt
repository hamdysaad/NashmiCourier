package com.mnasat.nashmi.courier.presentation.rate

import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.rate.OrderType
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.LastUnratedOrder
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.HistoryOrderDetailsUiState
import com.mnasat.nashmi.courier.presentation.models.OrderModel


object OrderMapper {

    fun mapOrderStateToLastUnratedOrderModel(order: LastUnratedOrder): UnratedOrderModel? {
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

    fun mapOrderStateToUnratedOrderModel(order: OrderModel): UnratedOrderModel? {
        return if (order.id.isNullOrEmpty()) return null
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

    fun mapOrderStateToUnratedOrderState(orderState: HistoryOrderDetailsUiState): UnratedOrderModel? {
        return if (orderState.isError) return null
        else
            UnratedOrderModel(
                orderId = orderState.order!!.orderId,
                orderNumber = orderState.order.orderNumber,
                orderType = orderState.order.orderType,
                raterUserType = UserType.DRIVER,
                user = UnratedOrderModel.User(
                    id = orderState.order.user.id,
                    userType = UserType.USER,
                    raterUserType = UserType.DRIVER,
                    name = orderState.order.user.name ?: "",
                    image = orderState.order.user.imageName
                )
            )
    }
}