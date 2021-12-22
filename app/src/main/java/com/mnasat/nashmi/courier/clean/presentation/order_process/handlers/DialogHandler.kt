package com.mnasat.nashmi.courier.clean.presentation.order_process.handlers

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import com.mnasat.nashmi.courier.presentation.cancelorder.CancelOrderDialog
import com.mnasat.nashmi.courier.presentation.dialog.InfoDialog
import com.mnasat.nashmi.courier.presentation.dialog.confirm.*
import com.mnasat.nashmi.courier.presentation.models.BuyerInfoModel
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.utiles.makeCall

@SuppressLint("StaticFieldLeak")
object DialogHandler {

    fun showConfirmReceivedOrderDialog(context: Context, callback: (() -> Unit)? = null) {
        ConfirmReceiveClientDialog(context).showDialog {
            callback?.invoke()
        }
    }

    fun showClientPayDialog(context: Context, callback: (() -> Unit)? = null) {
        AskUserPayOrderDialog(context).showDialog {
            callback?.invoke()
        }
    }

    fun showStoreReceiveDialog(context: Context, callback: (() -> Unit)? = null) {

        ConfirmReceiveStoreDialog(context).showDialog {
            callback?.invoke()
        }
    }


    fun showCancelOrderDialog(
        context: Context,
        orderType: Int,
        orderStatus: Int?,
        callback: ((OrderCancelReason, String?) -> Unit)? = null
    ) {
        CancelOrderDialog().showDialog(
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

    fun showConfirmSaveDocumentsDialog(context: Context, callback: (() -> Unit)? = null) {
        ConfirmSaveDocumentsDialog(context).showDialog {
            callback?.invoke()
        }
    }

    fun showDocumentsUpdateSuccessfullyDialog(context: Context, callback: (() -> Unit)? = null) {
        DocumentsChangeSuccessfullyDialog(context).showDialog {
            callback?.invoke()
        }
    }

    fun showUpdateDocumentsRejectedDialog(reason:String,context: Context, callback: (() -> Unit)? = null) {
        UpdateDocumentsRejectedDialog(reason,context).showDialog {
            callback?.invoke()
        }
    }

    fun showUpdateDocumentsApprovedDialog(context: Context, callback: (() -> Unit)? = null) {
        UpdateDocumentsApprovedDialog(context).showDialog {
            callback?.invoke()
        }
    }

}