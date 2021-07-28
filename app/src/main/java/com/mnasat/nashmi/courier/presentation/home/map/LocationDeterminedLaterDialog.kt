package com.mnasat.nashmi.courier.presentation.home.map

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView
import com.mnasat.nashmi.courier.R

/**
 * Created by Shehab on 12/04/2019.
 */


class LocationDeterminedLaterDialog(var context: Context) {
    var dialog: Dialog? = null

    var btnConfirm: Button? = null
    var tvDesc: TextView? = null

    fun showDialog(text: String) {
        dialog = Dialog(context)
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_location_determined_later)
        dialog?.setCancelable(true)
        btnConfirm = dialog?.findViewById(R.id.btnConfirmClaim)
        tvDesc = dialog?.findViewById(R.id.tvDesc)

        tvDesc?.text = text


        btnConfirm?.setOnClickListener {
            dialog?.dismiss()
        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog?.show()

    }


}
