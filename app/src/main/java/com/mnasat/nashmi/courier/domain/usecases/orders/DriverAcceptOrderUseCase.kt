package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.domain.finance.payment.GetAvailableWalletAmount
import base.shgardi.basestructure.domain.usecaes.general_config.GetGeneralConfigUseCase
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.usecases.orders.accept_order.AcceptOrderState
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.shgardi.socket.SocketStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

class DriverAcceptOrderUseCase @Inject constructor(
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val checkLocationInRangeUseCase: CheckLocationInRangeUseCase,
    private val getGeneralConfigUseCase: GetGeneralConfigUseCase,
    private val getAvailableWalletAmount: GetAvailableWalletAmount,
    private val ordersRepository: OrdersRepository
) {


    suspend operator fun invoke(orderModel: OrderModel?, coroutineContext: CoroutineContext = Dispatchers.Default) =
        withContext(coroutineContext) {

            val orderId = orderModel?.id
            if(orderId.isNullOrEmpty())
                return@withContext AcceptOrderState.OrderNotFound


            val generalConfig = getGeneralConfigUseCase.getGeneralConfig(coroutineContext)?.data

            val driverLocation = updateDriverLocationSingle.getCurrentLocation()
                ?: return@withContext AcceptOrderState.CantGetLocation

            val pickingUpLocation = orderModel.pickupLocation
                ?: return@withContext AcceptOrderState.OrderPickupNotFound


            val maxAcceptDistance = generalConfig?.maxAcceptDistance ?: 0
            val location2 = ShgardiLatLng(pickingUpLocation.latitude, pickingUpLocation.longitude)
            val isOrderInPickupRange = checkLocationInRangeUseCase(
                driverLocation,
                location2,
                maxAcceptDistance,
                coroutineContext
            )

            /*Check if order in pickup range*/
            if (isOrderInPickupRange.not()) {
                return@withContext AcceptOrderState.OrderNotInPickupRang
            }


            val courierBalanceLimitToAcceptOrder =
                generalConfig?.getCourierBalanceLimitToAcceptOrder() ?: 0f
            val canAcceptOnlineWithNegativeBalance =
                generalConfig?.getCanAcceptOnlineWithNegativeBalance() ?: true
            val isOnline = orderModel.isPaymentOnline()

            if (!canAcceptOnlineWithNegativeBalance && !isOnline) {
                val walletBalance =
                    getAvailableWalletAmount.getWalletBalance(coroutineContext).data?.response?.balance?.toFloat()
                        ?: return@withContext AcceptOrderState.CantGetWallet

                if (walletBalance < courierBalanceLimitToAcceptOrder)
                    return@withContext AcceptOrderState.CourierBalanceLimitToAcceptOrder
            }

            /*Accept with socket*/
            val acceptOrderResource = ordersRepository.acceptOrderSocket(orderId)

            if(acceptOrderResource.status == SocketStatus.SUCCESS)
                return@withContext AcceptOrderState.AcceptOrderSuccess(orderId)

            AcceptOrderState.AcceptOrderError(acceptOrderResource)
        }
}