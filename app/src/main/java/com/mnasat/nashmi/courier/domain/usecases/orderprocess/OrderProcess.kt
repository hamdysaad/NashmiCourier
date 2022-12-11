package com.mnasat.nashmi.courier.domain.usecases.orderprocess

import android.util.Log
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.asLiveData
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import com.mnasat.nashmi.courier.socket.CourierSocket
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderProcess @Inject constructor(
    val orderRepo: OrdersRepository,
    val courierSignalRService: CourierSocket
) {


    val orderRefreshLivedata = SingleLiveEvent<AbstractOrderStep?>()

    private var currentStep: AbstractOrderStep? = null

    //r E/testSocket: USER_ORDER__PAID_CONFIRMATION listener={"orderId":"cd862bda-ff76-445e-9570-f8d73e965ee6","isPaid":null}

    val orderPaidConfirmation = MediatorLiveData<AbstractOrderStep?>()
    val orderDeliveredConfirmation = MediatorLiveData<AbstractOrderStep?>()

    init {

        val isPaidConfirmation = courierSignalRService.userOrderPaidConfirmation.asLiveData()

        orderPaidConfirmation.addSource(isPaidConfirmation) {

            val isPaid = it
                .equals(currentStep?.orderModel?.id)

            if (isPaid) {
                currentStep?.orderModel?.isPaid = true
            }

            orderPaidConfirmation.postValue(currentStep)

        }

        orderPaidConfirmation.addSource(courierSignalRService.userOrderPaymentTypeUpdated.asLiveData()) {

            orderPaidConfirmation.postValue(currentStep)

        }

        val isUserOrderRecieveConfirmation = courierSignalRService.userOrderDeliveredConfirmation

        orderDeliveredConfirmation.addSource(isUserOrderRecieveConfirmation.asLiveData()) {

            val isDelivered = it?.equals(currentStep?.orderModel?.id) ?: false

            if (isDelivered) {
                currentStep?.orderModel?.isDelivered = true
            }

            orderDeliveredConfirmation.postValue(currentStep)
        }
    }

    private fun getCurrenctStep(): AbstractOrderStep? {
        return currentStep
    }

    fun changeOrderState(orderModel: OrderModel?): MediatorLiveData<NetworkResource<AbstractOrderStep?>> {

        val liveData = MediatorLiveData<NetworkResource<AbstractOrderStep?>>()

        val nextStep = getCurrenctStep()?.getNextStep(orderModel)


        if (nextStep == null) {
            liveData.value = NetworkResource.error<AbstractOrderStep>("Order Finished", null)
            return liveData
        }

        val orderStatusUpdated = nextStep.updateState()

        liveData.addSource(orderStatusUpdated) {

            if (it.status == Status.SUCCESS) {
                currentStep = nextStep
                orderModel?.orderStatus = currentStep?.getOrderStateEnum()?.status
                currentStep?.orderType = orderModel?.getOrderTypeEnum() ?: OrderType.NORMAL
                liveData.value = NetworkResource.success(currentStep)
            } else {
                liveData.value = NetworkResource(it.status, null, it.message)
            }
        }

        return liveData
    }

    fun sendIssueInvoice(issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<NetworkResource<AbstractOrderStep?>> {
        val liveData = MediatorLiveData<NetworkResource<AbstractOrderStep?>>()

        val orderModel = currentStep?.orderModel

        if (issueInvoiceModel.orderId == null) {
            liveData.value = NetworkResource.error<AbstractOrderStep>("empty order id", null)
            return liveData
        }

        //Invoke send Issue invoice
        Log.e("issueInvoiceModel", issueInvoiceModel.toString())

        //Socket invoke method
        val orderStatusUpdated = orderRepo.invokeSendIssueInvoice(issueInvoiceModel)

        liveData.addSource(orderStatusUpdated) {

            if (it.status == Status.SUCCESS) {
                orderModel?.orderStatus = currentStep?.getOrderStateEnum()?.status
                orderModel?.price = issueInvoiceModel.invoicePrice?.toDouble()

                if (orderModel?.shouldUpdateOrderToPickingUp() == true)
                    liveData.addSource(changeOrderState(orderModel)) {
                        if (it.status == Status.SUCCESS) {
                            liveData.value = NetworkResource.success(currentStep)
                            orderRefreshLivedata.value = currentStep
                        } else
                            liveData.value = NetworkResource(it.status, null, it.message)
                    }
                else {
                    liveData.value = NetworkResource.success(currentStep)
                    orderRefreshLivedata.value = currentStep
                }


            } else {
                liveData.value = NetworkResource(it.status, null, it.message)
            }
        }

        return liveData
    }


}