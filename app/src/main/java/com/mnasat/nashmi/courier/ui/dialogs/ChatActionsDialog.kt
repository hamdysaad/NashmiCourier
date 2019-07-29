package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.*

/**
 * Created by Shehab on 10/03/2018.
 */

class ChatActionsDialog : View.OnClickListener {

    interface ChatActionsListener {
        fun onChatActionsInteraction(type: Int)
    }

    var mListener: ChatActionsListener? = null
    internal var context: Context? = null
    private var dialog: Dialog? = null
    private var ivClose: ImageView? = null
    private var viewSelectImage: LinearLayout? = null
    private var viewShareLocation: LinearLayout? = null
    private var issuingAnInvoice: LinearLayout? = null
    private var cancelOrder: LinearLayout? = null
    private var makeAComplaint: LinearLayout? = null
    private var orderDetails: LinearLayout? = null
    private var cancelOrderLine: View? = null
    private var issue_invoice_line: View? = null
    private var stepNumber : Int?= null

    fun showDialog(activity: Activity, chatActionsListener: ChatActionsListener, isDisableCancelOrder: Boolean, stepNumber: Int) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.bottom_sheet_chat_actions)
        mListener = chatActionsListener

        viewSelectImage = dialog?.findViewById(R.id.view__select_image_chat)
        viewShareLocation = dialog?.findViewById(R.id.view__share_location_chat)
        issuingAnInvoice = dialog?.findViewById(R.id.IssuingAnInvoice)
        cancelOrder = dialog?.findViewById(R.id.cancelOrder)
        makeAComplaint = dialog?.findViewById(R.id.makeAComplaint)
        orderDetails = dialog?.findViewById(R.id.orderDetails)
        cancelOrderLine = dialog?.findViewById(R.id.cancelOrderLine)
        issue_invoice_line = dialog?.findViewById(R.id.issue_invoice_line)

        this.stepNumber = stepNumber
        if (FastSave.getInstance().getString(IS_ISSUE_INVOICED,"") != ""){
            issuingAnInvoice?.visibility = View.GONE
            issue_invoice_line?.visibility = View.GONE
        }

        if (stepNumber >= 2) {
            cancelOrder?.visibility = View.GONE
            cancelOrderLine?.visibility = View.GONE
        }

        if (isDisableCancelOrder) {
            cancelOrder?.visibility = View.GONE
            cancelOrderLine?.visibility = View.GONE
        }

        viewSelectImage?.setOnClickListener(this)
        viewShareLocation?.setOnClickListener(this)
        issuingAnInvoice?.setOnClickListener(this)
        cancelOrder?.setOnClickListener(this)
        ivClose?.setOnClickListener(this)
        orderDetails?.setOnClickListener(this)
        makeAComplaint?.setOnClickListener(this)

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()
    }

    override fun onClick(v: View?) {
        when (v) {
            viewSelectImage -> {
                mListener?.onChatActionsInteraction(SELECT_IMAGE)
                dialog?.dismiss()
            }
            issuingAnInvoice -> {
                if (stepNumber != null && stepNumber!! < 2)
                    Toast.makeText(context,context?.getString(R.string.cant_issue_invoice),Toast.LENGTH_SHORT).show()
                else {
                    mListener?.onChatActionsInteraction(ISSUING_INVOICE)
                    dialog?.dismiss()
                }
            }
            viewShareLocation -> {
                mListener?.onChatActionsInteraction(SHARE_LOCATION)
                dialog?.dismiss()
            }
            cancelOrder -> {
                mListener?.onChatActionsInteraction(CANCEL_ORDER)
                dialog?.dismiss()
            }
            makeAComplaint -> {
                mListener?.onChatActionsInteraction(MAKE_COMPLAINT)
                dialog?.dismiss()
            }
            orderDetails -> {
                mListener?.onChatActionsInteraction(CURRENT_ORDER_DETAILS)
                dialog?.dismiss()
            }

        }
    }
}


