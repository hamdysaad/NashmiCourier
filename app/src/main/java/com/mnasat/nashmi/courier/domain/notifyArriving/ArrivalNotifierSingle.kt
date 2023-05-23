package com.mnasat.nashmi.courier.domain.notifyArriving

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArrivalNotifierSingle @Inject constructor(
    private val runningOrders: RunningOrders,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val notifyArrivingToDropFor45minutesUseCase: NotifyArrivingToDropFor45minutesUseCase,
    private val notifyArrivingToPackagePickupUseCase: NotifyArrivingToPackagePickupUseCase,
    private val notifyArrivingToDropOffUseCase: NotifyArrivingToDropOffUseCase,

    ) {
    init {
        addObservers()
    }

    private fun addObservers() {
        CoroutineScope(Dispatchers.Default).launch {
            runningOrders.currentOrdersState.collectLatest {
                it.data?.forEach { order ->
                    val arrivingType = getArrivalType(order)
                    notifyArriving(arrivingType, order.id)
                }
            }
        }
    }

    private fun getArrivalType(order: RunningOrdersResponse): NotifyArrivingType {


        return NotifyArrivingType.NotArriving
    }

    private fun notifyArriving(type: NotifyArrivingType, orderId: String?) {
        when (type) {
            NotifyArrivingType.NotifyArrivingToDropFor45minutes -> {
                notifyArrivingToDropFor45minutes(orderId)
            }

            NotifyArrivingType.NotifyArrivingToPackagePickup -> {
                notifyArrivingToPackagePickup(orderId)
            }

            NotifyArrivingType.NotifyArrivingToDropOff -> {
                notifyArrivingToDropOff(orderId)
            }

            NotifyArrivingType.NotArriving -> {

            }
        }
    }

    private fun notifyArrivingToDropFor45minutes(orderId: String?) {
        val model = NotifyArrivingModel(orderId)
        notifyArrivingToDropFor45minutesUseCase.invoke(model)
    }

    private fun notifyArrivingToPackagePickup(orderId: String?) {
        val model = NotifyArrivingModel(orderId)
        notifyArrivingToPackagePickupUseCase.invoke(model)
    }

    private fun notifyArrivingToDropOff(orderId: String?) {
        val model = NotifyArrivingModel(orderId)
        notifyArrivingToDropOffUseCase.invoke(model)
    }
}