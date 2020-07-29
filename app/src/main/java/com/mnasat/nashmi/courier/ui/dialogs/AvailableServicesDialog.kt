package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.Window
import android.widget.Button
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.availableClaimResponse.ClaimResponse
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity

class AvailableServicesDialog {

    var dialog: Dialog? = null

    private var cl_ncb: ConstraintLayout? = null
    private var cl_stc: ConstraintLayout? = null
    private var btnDone: Button? = null
    var context: Context? = null

    fun showDialog(activity: Activity, ncb: ClaimResponse?, stc: ClaimResponse?) {
        dialog = BottomSheetDialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.layout_accounts2)
        dialog?.setCancelable(true)


        cl_ncb = dialog?.findViewById(R.id.cl_ncb)
        cl_stc = dialog?.findViewById(R.id.cl_stc)
//        btnDone = dialog?.findViewById(R.id.btnDone)

        if (ncb?.isAvailable == false)
            cl_ncb?.visibility = View.GONE
        if (stc?.isAvailable == false)
            cl_stc?.visibility = View.GONE
        cl_ncb?.setOnClickListener {
            dialog?.dismiss()
            (activity as MainActivity).navController!!.navigate(R.id.accountDetailsFragment)

        }


        cl_stc?.setOnClickListener {
            dialog?.dismiss()
            (activity as MainActivity).navController!!.navigate(R.id.stcFragment)

        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if (!activity.isFinishing)
            dialog?.show()
    }
}