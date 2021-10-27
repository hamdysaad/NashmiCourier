package com.mnasat.nashmi.courier.clean.presentation.order_process.handlers

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import com.mnasat.nashmi.courier.presentation.cancelorder.CancelOrderDialog
import com.mnasat.nashmi.courier.presentation.dialog.InfoDialog
import com.mnasat.nashmi.courier.presentation.dialog.confirm.AskUserPayOrderDialog
import com.mnasat.nashmi.courier.presentation.dialog.confirm.ConfirmOrderPaidDialog
import com.mnasat.nashmi.courier.presentation.dialog.confirm.ConfirmReceiveClientDialog
import com.mnasat.nashmi.courier.presentation.dialog.confirm.ConfirmReceiveStoreDialog
import com.mnasat.nashmi.courier.presentation.models.BuyerInfoModel
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.utiles.makeCall

@SuppressLint("StaticFieldLeak")
object DialogHandler {

    private var confirmReceiveOrderDialog: ConfirmReceiveClientDialog? = null
    private var clientPaidDialog: AskUserPayOrderDialog? = null
    private var storeConfirmReceiveDialog: ConfirmReceiveStoreDialog? = null


    private var cancelOrderDialog: CancelOrderDialog? = null


    fun showConfirmReceivedOrderDialog(context: Context, callback: (() -> Unit)? = null) {
        if (confirmReceiveOrderDialog == null) confirmReceiveOrderDialog =
            ConfirmReceiveClientDialog(context)

        confirmReceiveOrderDialog?.showDialog {
            callback?.invoke()
        }
    }

    fun showClientPayDialog(context: Context, callback: (() -> Unit)? = null) {
        if (clientPaidDialog == null) clientPaidDialog =
            AskUserPayOrderDialog(context)

        clientPaidDialog?.showDialog {
            callback?.invoke()
        }
    }

    fun showStoreReceiveDialog(context: Context, callback: (() -> Unit)? = null) {
        if (storeConfirmReceiveDialog == null) storeConfirmReceiveDialog =
            ConfirmReceiveStoreDialog(context)

        storeConfirmReceiveDialog?.showDialog {
            callback?.invoke()
        }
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