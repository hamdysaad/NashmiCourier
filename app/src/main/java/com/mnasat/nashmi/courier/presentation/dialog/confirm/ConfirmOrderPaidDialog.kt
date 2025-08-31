package com.mnasat.nashmi.courier.presentation.dialog.confirm

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import base.coreresource.BaseColors
import com.mnasat.nashmi.courier.R


class ConfirmOrderPaidDialog(context: Context) : ConfirmDialogBase(context) {


    override fun setDesc() {
        binding?.tvDesc?.text = context.getString(R.string.paid_electronic_description)
        showDescription()
    }

    override fun showDescription() {
        binding?.tvDesc?.isVisible = true
    }

    override fun setTitle() {
        binding?.tvTitle?.text = context.getString(R.string.paid_electronic)
        binding?.tvTitle?.setTextColor(ContextCompat.getColor(context, R.color.olive_drape))
    }

    override fun setIcon() {
        binding?.ivIcon?.setImageResource(R.drawable.ic_paid_electronic)
    }

    override fun setDoneButtonText() {
        binding?.btnConfirmClaim?.apply {
            setTextColor(R.string.confirm)
            setText(R.string.confirm)
            backgroundTintList =
                ContextCompat.getColorStateList(context, BaseColors.colorMostlyPureOrange);
        }
    }

}
