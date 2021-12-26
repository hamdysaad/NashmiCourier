package com.mnasat.nashmi.courier.presentation.dialog.confirm

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.*
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogConfirmBaseBinding

abstract class ConfirmDialogBase(protected val context: Context) {

    protected var binding: DialogConfirmBaseBinding? = null

    private var dialog: Dialog? = null

    fun showDialog(onConfirm: (() -> Unit?)? = null) {
        if (dialog?.isShowing == true)
            return


        dialog = Dialog(context)

        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_confirm_base, null, false
        )



        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        binding?.root?.let { dialog?.setContentView(it) }

        binding?.btnConfirmClaim?.setOnClickListener {
            dialog?.dismiss()
            onConfirm?.invoke()
        }

        binding?.btnCancelClaim?.setOnClickListener {
            dialog?.dismiss()
        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window!!.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.show()

        setDesc()
        setTitle()
        setIcon()
        showCancelButton()
        showDescription()
        setDoneButtonText()
    }

    abstract fun setDesc()

    abstract fun setTitle()

    abstract fun setIcon()

    open fun showCancelButton(){
        binding?.btnCancelClaim?.visibility = View.GONE
    }

    open fun showDescription(){
        binding?.tvDesc?.visibility = View.GONE
    }

    open fun setDoneButtonText(){
        binding?.btnConfirmClaim?.text = context.getString(R.string.yes)
    }

}
