package com.mnasat.nashmi.courier.clean.presentation.order_process

import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason

interface OnCancelReasonConfirm {

    fun onConfirm(reason: OrderCancelReason, extra: String?)

}