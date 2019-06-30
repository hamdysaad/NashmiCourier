package com.mnasat.nashmi.courier.ui.dialogs.rate

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.rate.RateInfo
import com.mnasat.nashmi.courier.utilis.CLIENT_DATA

import kotlinx.android.synthetic.main.dialog_rate.*

class RateDialog {

    interface RateDialogListener {
        fun onSendRate(rateInfo: RateInfo)
    }

    var dialog: Dialog? = null
    lateinit var rateInfo: RateInfo
    private lateinit var btnSend: Button
    private lateinit var mListener: RateDialogListener


    fun showDialog(context: Activity, listener: RateDialogListener) {

        dialog = Dialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(R.layout.dialog_rate)

        rateInfo = RateInfo()

        mListener = listener
        btnSend = dialog!!.findViewById(R.id.btn_send_rate)
        btnSend.setOnClickListener {
            rateInfo.notes = dialog!!.et_notes_rate.text.toString()
            rateInfo.rate = dialog!!.rateBar_rate.rating
            mListener.onSendRate(rateInfo)
            dialog?.dismiss()
        }

        dialog!!.rateBar_rate.setOnRatingBarChangeListener { ratingBar, rating, fromUser ->
            dialog!!.btn_send_rate.isEnabled = rating > 0f
        }

        val orderState = FastSave.getInstance().getObject(CLIENT_DATA, Response::class.java)
        dialog?.tv_driver_name_rate?.text = orderState.user.fullName
        Glide.with(context).load(orderState.user.profilePictureUrl).into(dialog?.iv_driver_image_rate)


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

    fun dismissRateDialog(){
        dialog?.dismiss()
    }



}