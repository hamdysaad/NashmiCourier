package com.mnasat.nashmi.courier.clean.presentation.order_process.handlers

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import com.mnasat.nashmi.courier.presentation.cancelorder.CancelOrderDialog
import com.mnasat.nashmi.courier.presentation.dialog.InfoDialog
import com.mnasat.nashmi.courier.presentation.dialog.OrderAlertConfirmOrderDialog
import com.mnasat.nashmi.courier.presentation.models.BuyerInfoModel
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.utiles.makeCall

@SuppressLint("StaticFieldLeak")
object DialogHandler {

    private var orderAlertConfirmOrderDialog: OrderAlertConfirmOrderDialog? = null
    private var cancelOrderDialog: CancelOrderDialog? = null


    fun showOrderAlertConfirmDialog(context: Context, callback: (() -> Unit)? = null) {
        if (orderAlertConfirmOrderDialog == null) orderAlertConfirmOrderDialog =
            OrderAlertConfirmOrderDialog(context)

        orderAlertConfirmOrderDialog?.showDialog(object :
            OrderAlertConfirmOrderDialog.OrderAlertDialogInterface {
            override fun onDialogConfirmed() {
                callback?.invoke()
            }
        })
    }

    fun showCancelOrderDialog(
        context: Context,
        orderType: Int,
        orderStatus: Int?,
        callback: ((OrderCancelReason, String?) -> Unit)? = null
    ) {
        if (cancelOrderDialog == null) cancelOrderDialog = CancelOrderDialog()

        cancelOrderDialog?.showDialog(
            context,
            object : CancelOrderDialog.ConfirmOrderCanclationListener {

                override fun onConfirm(reason: OrderCancelReason, extra: String?) {
                    callback?.invoke(reason, extra)
                }
            }, orderType, orderStatus
        )
    }

    fun showCallUserDialog(user: BuyerInfoModel?, activity: Activity) {

        try {
            val callDialog = InfoDialog()
            callDialog.user = user
            callDialog.showDialog(activity, object : InfoDialog.UserDialogListener {
                override fun onDialogDismissed() {
                }

                override fun onDialogConfirmed(phoneNumber: String) {
                    makeCall(activity, phoneNumber)
                }
            })
        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    }
}