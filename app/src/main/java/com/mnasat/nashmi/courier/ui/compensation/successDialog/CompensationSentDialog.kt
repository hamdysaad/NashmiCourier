package com.mnasat.nashmi.courier.ui.compensation.successDialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.list.CompensationListAdapter
import com.mnasat.nashmi.courier.ui.compensation.model.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.model.CompensationStatus
import com.mnasat.nashmi.courier.ui.compensation.model.OrderItem
import kotlinx.android.synthetic.main.dialog_compensation_order_number.*
import kotlinx.android.synthetic.main.dialog_compensation_policy.*
import java.util.ArrayList

class CompensationSentDialog {


    var mContext: Activity? = null
    var dialog: Dialog? = null


    fun showDialog(activity: Activity) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.dialog_compensation_success)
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

        dialog!!.btnOkCompensationPolicy.setOnClickListener {
            dialog!!.dismiss()
        }
    }


}


