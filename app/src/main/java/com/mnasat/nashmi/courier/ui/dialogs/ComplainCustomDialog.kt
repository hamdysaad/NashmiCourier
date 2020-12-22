package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.jakewharton.rxbinding.widget.RxTextView

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.RegionsListAdapter
import com.mnasat.nashmi.courier.model.regions.City
import com.mnasat.nashmi.courier.model.regions.RegionResponse
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.compensation.activity.CompensationActivity
import rx.android.schedulers.AndroidSchedulers
import java.lang.Exception
import java.util.concurrent.TimeUnit

/**
 * Created by Shehab on 10/03/2018.
 */

class ComplainCustomDialog : View.OnClickListener {

    var dialog: Dialog? = null
    private var tvComplainNumber: TextView? = null
    private var btnSubmit: Button? = null
    private var activity: Activity? = null

    fun showComplainDialog(orderNumber: String?, mActivity: Activity) {
        dialog = Dialog(mActivity)
        activity = mActivity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.layout_complain_dialog)
        dialog?.setCancelable(true)

        tvComplainNumber = dialog?.findViewById(R.id.tvComplainNumber)
        btnSubmit = dialog?.findViewById(R.id.btnSubmit)
        tvComplainNumber?.text = orderNumber


        btnSubmit?.setOnClickListener(this)
        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog?.show()
    }

    override fun onClick(v: View?) {
        when (v) {
            btnSubmit -> {
                try {
                    dialog?.dismiss()
                    activity?.onBackPressed()
//                    (activity as MainActivity).navController?.navigate(R.id.orderProcessFragment)
                } catch (e: Exception) {
                }


            }
        }
    }
}
