package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogPremiumApplicationPopupBinding
import com.mnasat.nashmi.courier.databinding.DialogPremiumTermsBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.TermsAndConditionsAdapter

class DialogPremiumTerms {

    var dialog: Dialog? = null
    var binding: DialogPremiumTermsBinding? = null

    fun showDialog(
        context: Context,
        items: List<String>?,
        mCallback: (() -> Unit)? = null
    ) {
        dialog = Dialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_premium_region_selection)
        dialog?.setCancelable(false)

        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_premium_terms, null, false
        )

        dialog?.setContentView(binding?.root!!)

        val adapter = TermsAndConditionsAdapter(context, items)
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

        binding?.rv.apply {
            this?.layoutManager = layoutManager
            this?.adapter = adapter
        }

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.CENTER)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationPopUp)

        if (dialog?.isShowing == false)
            dialog?.show()

        binding?.ivClose?.setOnClickListener {
            mCallback?.invoke()
            dialog?.dismiss()
        }
    }
}