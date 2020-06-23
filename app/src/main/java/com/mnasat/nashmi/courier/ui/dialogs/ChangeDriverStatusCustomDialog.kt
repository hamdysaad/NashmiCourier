package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.NetworkingUtils

/**
 * Created by Shehab on 10/03/2018.
 */

class ChangeDriverStatusCustomDialog {


    interface ChangeStatusListener {
        fun changeStatus(id: Int)
        fun onUpdateOrderCanceled()
    }

    var dialog: Dialog? = null
    private var tvCancelOrder: TextView? = null
    private var tvProcessed: TextView? = null
    private var cLCancelOrder: ConstraintLayout? = null
    private var cLProcessed: ConstraintLayout? = null
    private var btnDone: Button? = null
    private var btnNo: Button? = null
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
        btnNo = dialog?.findViewById(R.id.btnNo)



        btnNo?.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                changeStatusListener.onUpdateOrderCanceled()
                dialog!!.dismiss()
            }else{
                Toast.makeText(activity,activity.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        }



        btnDone?.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                changeStatusListener.changeStatus(id)
                dialog?.dismiss()
            }else{
                Toast.makeText(activity,activity.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if(!activity.isFinishing)
        dialog?.show()
    }
}
