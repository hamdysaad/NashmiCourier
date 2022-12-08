package com.mnasat.nashmi.courier.presentation.confirmOrderWasReady

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.NewConfirmOrderWasReadyDialogFragmentBinding

class NewConfirmOrderWasReadyDialogFragment : DialogFragment() {
    private lateinit var binding: NewConfirmOrderWasReadyDialogFragmentBinding
    private lateinit var mListener: ConfirmOrderWasReadyInterface

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = NewConfirmOrderWasReadyDialogFragmentBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(context)
            .setView(binding.root)
        val dialog = builder.create()
        dialog.window?.decorView?.setBackgroundResource(R.drawable.white_border_cornered_bg)
        binding.ivClose.setOnClickListener {
            mListener.skip()
        }
        return dialog
    }

    companion object {
        fun start(
            activity: AppCompatActivity,
            listener: ConfirmOrderWasReadyInterface
        ): NewConfirmOrderWasReadyDialogFragment {
            val dialog = NewConfirmOrderWasReadyDialogFragment()
            dialog.mListener = listener
            activity.supportFragmentManager.let {
                dialog.show(it, dialog.tag)
            }
            return dialog
        }
    }

    interface ConfirmOrderWasReadyInterface {
        fun onYesClicked()
        fun onNoClicked()
        fun skip()
    }

}