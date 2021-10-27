package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FinalActivityNewOrderProcessBinding
import kotlinx.android.synthetic.main.order_process_details.*


class NewOrderProcessBottomSheet(
    val activity: NewOrderProcessActivity,
    val viewModel: NewOrderProcessViewModel
) {

    var dialog: BottomSheetDialog? = null

    var context: Context? = null

    var binding : FinalActivityNewOrderProcessBinding? = null

    init {
        init()
    }

    fun init() {
        dialog = BottomSheetDialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)

        dialog?.window?.setDimAmount(0f)

        binding =  DataBindingUtil.inflate<FinalActivityNewOrderProcessBinding>(
            LayoutInflater.from(activity),
            R.layout.final_activity_new_order_process,
            null,
            false
        )
        binding?.apply {
            activity = this@NewOrderProcessBottomSheet.activity
            viewModel = this@NewOrderProcessBottomSheet.viewModel
            lifecycleOwner = this@NewOrderProcessBottomSheet.activity
        }

        dialog?.setContentView(binding?.root ?: return)
        dialog?.setCancelable(false)

        dialog?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED

        dialog?.behavior?.peekHeight = (getScreenHeight() * 0.32).toInt()


        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog?.setCanceledOnTouchOutside(false)

        dialog?.setOnKeyListener { _, keyCode, _ ->
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                dialog?.dismissWithAnimation = true
                dialog?.dismiss()
            }
            true
        }

        dialog?.setOnDismissListener {
            activity.finish()
        }


    }

    fun show() {
        if (activity.isFinishing) return
        if (dialog?.isShowing == true) return
        dialog?.show()
    }

    fun dismiss() {
        if (dialog?.isShowing == true) {
            dialog?.dismissWithAnimation = true
            dialog?.dismiss()
        }
    }

    private fun getScreenHeight(): Int = Resources.getSystem().displayMetrics.heightPixels


}