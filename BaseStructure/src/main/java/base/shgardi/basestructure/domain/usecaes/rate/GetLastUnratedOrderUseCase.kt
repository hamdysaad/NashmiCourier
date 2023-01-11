package base.shgardi.basestructure.domain.usecaes.rate

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.models.response.rate.LastUnratedOrderResponse
import base.shgardi.basestructure.data_layer.repositories.rate.OrderRateRepository
import base.shgardi.basestructure.presentation.rate.OrderType
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetLastUnratedOrderUseCase @Inject constructor(
    private val orderRateRepository: OrderRateRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(raterTypeId: Int): UnratedOrderModel? {
        return withContext(dispatcher) {
            val result = orderRateRepository.getLastUnratedOrder()
            return@withContext if (result.status == Status.SUCCESS && result.data != null)
                mapToUnratedOrderModel(raterTypeId, result.data)
            else null
        }
    }

    private fun mapToUnratedOrderModel(
        userTypeId: Int,
        lastUnratedOrder: LastUnratedOrderResponse.Response
    ): UnratedOrderModel? {
        return when (userTypeId) {
            UserType.USER.typeId -> mapToUnratedOrderModelAsUser(lastUnratedOrder)
            UserType.DRIVER.typeId -> mapToUnratedOrderModelAsDriver(lastUnratedOrder)
            else -> throw IllegalArgumentException("Unexpected user type")
        }
    }

    private fun mapToUnratedOrderModelAsDriver(lastUnratedOrder: LastUnratedOrderResponse.Response): UnratedOrderModel? {
        return if (lastUnratedOrder.orderId.isEmpty()) null
        else UnratedOrderModel(
            orderId = lastUnratedOrder.orderId,
            orderNumber = lastUnratedOrder.orderNumber,
            orderType = OrderType.Type.fromType(lastUnratedOrder.orderType)
                ?: OrderType.Type.FOOD,
            raterUserType = UserType.DRIVER.typeId,
            user = UnratedOrderModel.User(
                id = lastUnratedOrder.userId,
                name = lastUnratedOrder.userName?: "",
                userType = UserType.USER.typeId,
                raterUserType = UserType.DRIVER.typeId,
                image = lastUnratedOrder.userProfilePictureUrl
            )
        )
    }

    private fun mapToUnratedOrderModelAsUser(lastUnratedOrder: LastUnratedOrderResponse.Response): UnratedOrderModel {
        return UnratedOrderModel(
            orderId = lastUnratedOrder.orderId,
            orderNumber = lastUnratedOrder.orderNumber,
            orderType = OrderType.Type.fromType(
                lastUnratedOrder.orderType
            ) ?: OrderType.Type.FOOD,
            raterUserType = UserType.USER.typeId,
            driver = if (lastUnratedOrder.driverId.isNotEmpty()) UnratedOrderModel.User(
                id = lastUnratedOrder.driverId,
                name = lastUnratedOrder.userName?: "",
                userType = UserType.DRIVER.typeId,
                raterUserType = UserType.USER.typeId,
                image = lastUnratedOrder.userProfilePictureUrl
            ) else null,
            store = if (lastUnratedOrder.orderType == OrderType.FOOD && !lastUnratedOrder.storeId.isNullOrEmpty())
                UnratedOrderModel.User(
                    id = lastUnratedOrder.storeId,
                    name = lastUnratedOrder.storeName ?: "",
                    userType = UserType.STORE.typeId,
                    raterUserType = UserType.USER.typeId,
                    image = lastUnratedOrder.storeProfilePictureUrl
                )
            else null
        )
    }

}