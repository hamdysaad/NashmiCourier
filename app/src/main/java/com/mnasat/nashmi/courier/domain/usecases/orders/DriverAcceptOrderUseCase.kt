package com.mnasat.nashmi.courier.domain.usecases.orders

import app.shgardi.generalconfig.GeneralConfigSingle
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.responses.AcceptOrderModel
import com.mnasat.nashmi.courier.domain.usecases.orders.accept_order.AcceptOrderState
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.shgardi.network.Status
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import shgardi.lib.wallet.domain.use_case.WalletAmountUseCase
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

class DriverAcceptOrderUseCase @Inject constructor(
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val checkLocationInRangeUseCase: CheckLocationInRangeUseCase,
    private val generalConfigSingle: GeneralConfigSingle,
    private val getAvailableWalletAmount: WalletAmountUseCase,
    private val ordersRepository: OrdersRepository
) {


    suspend operator fun invoke(orderModel: OrderModel?, acceptOrderModel: AcceptOrderModel, coroutineContext: CoroutineContext = Dispatchers.Default) =
        withContext(coroutineContext) {

            val orderId = orderModel?.id
            if(orderId.isNullOrEmpty())
                return@withContext AcceptOrderState.OrderNotFound


            val generalConfig = generalConfigSingle.getGeneralConfig(coroutineContext)

            val driverLocation = updateDriverLocationSingle.getCurrentLocation()
                ?: return@withContext AcceptOrderState.CantGetLocation

            val pickingUpLocation = orderModel.pickupLocation
                ?: return@withContext AcceptOrderState.OrderPickupNotFound


            val maxAcceptDistance = generalConfig?.getMaxAcceptDistance() ?: 5000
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

            val canAcceptOnlineWithNegativeBalance = generalConfig?.getCanAcceptOnlineWithNegativeBalance() ?: true
            val isOnline = orderModel.isPaymentOnline()


            /*Check Wallet balance greater than limit*/
            if (!(canAcceptOnlineWithNegativeBalance && isOnline)) {
                val courierBalanceLimitToAcceptOrder = generalConfig?.getCourierBalanceLimitToAcceptOrder() ?: 0f
                val walletBalance =  getAvailableWalletAmount.invoke().data ?: 0f
                 if(walletBalance < courierBalanceLimitToAcceptOrder)
                     return@withContext AcceptOrderState.CantGetWallet
            }

            val acceptOrderResource = ordersRepository.driverAcceptOrder(acceptOrderModel)

            if(acceptOrderResource.status == Status.SUCCESS)
                return@withContext AcceptOrderState.AcceptOrderSuccess(orderId)

            AcceptOrderState.AcceptOrderError(acceptOrderResource)
        }
}