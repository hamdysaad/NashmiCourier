package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.support.constraint.ConstraintLayout
import android.support.v4.content.ContextCompat
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.TextView

import com.mnasat.nashmi.courier.R

/**
 * Created by Shehab on 10/03/2018.
 */

class ChangeDriverStatusCustomDialog {


    interface ChangeStatusListener {
        fun changeStatus(id: Int)
    }

    var dialog: Dialog? = null
    private var tvCancelOrder: TextView? = null
    private var tvProcessed: TextView? = null
    private var cLCancelOrder: ConstraintLayout? = null
    private var cLProcessed: ConstraintLayout? = null
    private var btnDone: Button? = null
    var changeStatusListener: ChangeStatusListener? = null

    var context: Context? = null
    var id: Int = 1

    fun showDialog(activity: Activity, changeStatusListener: ChangeStatusListener) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.order_status_custom_dialog)
        dialog?.setCancelable(true)

        this.changeStatusListener = changeStatusListener

        tvCancelOrder = dialog?.findViewById(R.id.tvCancelOrder)
        tvProcessed = dialog?.findViewById(R.id.tvCancelOrder)
        cLCancelOrder = dialog?.findViewById(R.id.cLCancelOrder)
        cLProcessed = dialog?.findViewById(R.id.cLProcessed)
        btnDone = dialog?.findViewById(R.id.btnDone)


        cLCancelOrder!!.setOnClickListener {
            id = 0
            tvCancelOrder?.setTextColor(ContextCompat.getColor(context!!,R.color.selectiveyellow))
            tvProcessed?.setTextColor(ContextCompat.getColor(context!!,R.color.darkjunglegreen))

        }


        cLProcessed!!.setOnClickListener {
            id = 1
            tvProcessed?.setTextColor(ContextCompat.getColor(context!!,R.color.yellow_orange))
            tvCancelOrder?.setTextColor(ContextCompat.getColor(context!!,R.color.darkjunglegreen))

        }



        btnDone?.setOnClickListener {
            changeStatusListener.changeStatus(id)
            dialog?.dismiss()
        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.show()
    }
}
