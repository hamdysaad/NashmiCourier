package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.BottomConfirmationLayoutBinding
import com.mnasat.nashmi.courier.databinding.FinalActivityNewOrderProcessBinding
import com.mnasat.nashmi.courier.domain.models.responses.ClaimResponse
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import android.content.DialogInterface
import android.content.res.Resources
import android.view.KeyEvent
import com.google.android.material.bottomsheet.BottomSheetBehavior


class NewOrderProcessBottomSheet(
    val activity: NewOrderProcessActivity,
    val viewModel: NewOrderProcessViewModel
) {

    var dialog: BottomSheetDialog? = null

    var context: Context? = null

    init {
        init()
    }

    fun init() {
        dialog = BottomSheetDialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val binding = DataBindingUtil.inflate<FinalActivityNewOrderProcessBinding>(
            LayoutInflater.from(activity),
            R.layout.final_activity_new_order_process,
            null,
            false
        )
        binding.apply {
            activity = this@NewOrderProcessBottomSheet.activity
            viewModel = this@NewOrderProcessBottomSheet.viewModel
            lifecycleOwner  = this@NewOrderProcessBottomSheet.activity
        }

        dialog?.setContentView(binding.root)
        dialog?.setCancelable(false)

        dialog?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED

        dialog?.behavior?.peekHeight = (getScreenHeight() * 0.37).toInt()


        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog?.setCanceledOnTouchOutside(false)

        dialog?.setOnKeyListener { _, keyCode, _ ->
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                dialog?.dismiss()
                activity.finish()
            }
            true
        }


    }

    fun show() {
        if (dialog?.isShowing == true) return
        dialog?.show()
    }

    fun dismiss() {
        if (dialog?.isShowing == true)
            dialog?.dismissWithAnimation
    }

    private fun getScreenHeight(): Int = Resources.getSystem().displayMetrics.heightPixels



}