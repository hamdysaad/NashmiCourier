package com.mnasat.nashmi.courier.presentation.home.orderpanel

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.mnasat.nashmi.courier.databinding.HintDialogBinding

class HintDialogFragment(private val mContext: Context) : DialogFragment() {
    private lateinit var binding: HintDialogBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = HintDialogBinding.inflate(layoutInflater)
        val dialog = Dialog(mContext)
        dialog.setContentView(binding.root)
        binding.ivClose.setOnClickListener {
            dismiss()
        }
        binding.btnOk.setOnClickListener {
            dismiss()
        }
        return dialog
    }
}