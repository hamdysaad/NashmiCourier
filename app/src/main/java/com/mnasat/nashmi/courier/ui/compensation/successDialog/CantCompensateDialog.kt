package com.mnasat.nashmi.courier.ui.compensation.successDialog

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.bean.OrderItem
import com.mnasat.nashmi.courier.ui.compensation.ordersDialog.SelectOrderDialog
import kotlinx.android.synthetic.main.dialog_cant_compensate.*
import kotlinx.android.synthetic.main.dialog_compensation_policy.*
import kotlinx.android.synthetic.main.dialog_compensation_success.*

class CantCompensateDialog {


    var mContext: Activity? = null
    var dialog: Dialog? = null



    fun showDialog(activity: Activity) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.dialog_cant_compensate)
        mContext = activity


        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.CENTER)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationPopUp)
        dialog?.show()



        dialog!!.btnOkCantCompensation.setOnClickListener {
            dialog!!.dismiss()
        }
    }


}


