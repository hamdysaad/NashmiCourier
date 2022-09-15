package com.mnasat.nashmi.courier.presentation.confirmOrderWasReady

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ConfirmOrderWasReadyDialogFragmentBinding

class ConfirmOrderWasReadyDialogFragment : DialogFragment() {
    private lateinit var binding: ConfirmOrderWasReadyDialogFragmentBinding
    private lateinit var mListener: ConfirmOrderWasReadyInterface

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = ConfirmOrderWasReadyDialogFragmentBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(context)
            .setView(binding.root)
        val dialog = builder.create()
        dialog.window?.decorView?.setBackgroundResource(R.drawable.gray_border_cornered_bg)
        binding.tvSkipClicked.setOnClickListener {
            mListener.skip()
        }
        binding.btnYes.setOnClickListener {
            mListener.onYesClicked()
        }
        binding.btnNo.setOnClickListener {
            mListener.onNoClicked()
        }
        return dialog
    }

    companion object {
        fun start(
            activity: AppCompatActivity,
            listener: ConfirmOrderWasReadyInterface
        ): ConfirmOrderWasReadyDialogFragment {
            val dialog = ConfirmOrderWasReadyDialogFragment()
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