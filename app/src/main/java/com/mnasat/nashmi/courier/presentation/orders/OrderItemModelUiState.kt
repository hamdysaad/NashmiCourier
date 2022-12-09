package com.mnasat.nashmi.courier.presentation.orders

import com.mnasat.nashmi.courier.presentation.models.OrderModel


abstract class OrderItemModelUiState<LISTENER : Any>(private val model: OrderModel) : OrderItemUiState<LISTENER> {

    override fun areItemsTheSame(newItem: OrderItemUiState<LISTENER>): Boolean {
        if (newItem is OrderItemModelUiState) {
            return newItem.getModel().getOrderId() == getModel().getOrderId()
        }
        return false
    }

    override fun isContentEquals(newItem: OrderItemUiState<LISTENER>): Boolean {
        if (newItem is OrderItemModelUiState) {
            return newItem.getModel() == getModel()
        }
        return false
    }


    fun getModel() = model

//    fun getOrderSteps() = model.getOrderSteps()
//
//    fun showConfirmBtn() = showConfirmCustomerReceiverOrder() || isShowConfirmOrder()
//
//    private fun isShowConfirmOrder() = getModel().isOrderNeedConfirmation()
//
//    open fun showConfirmCustomerReceiverOrder() = model.isPickup() && getStepNumber() == PickupOrderStatusEnum.ORDER_PREPARED.state
//
//    open fun showInPreparingBtn()  = showInPreparingText().not()
//
//    open fun showInPreparingText() = getModel().isInPreparation()
//
//    open fun showPreparedBtn()     = showPreparedText().not() //|| (model.isPickup() &&  getStepNumber() >= PickupOrderStatusEnum.ORDER_ACCEPTED.state && getStepNumber() < PickupOrderStatusEnum.ORDER_PREPARED.state)
//
//    open fun showPreparedText()    =  getModel().isOrderPrepared() //(model.isPickup() && getStepNumber() == PickupOrderStatusEnum.ORDER_PREPARED.state)

}