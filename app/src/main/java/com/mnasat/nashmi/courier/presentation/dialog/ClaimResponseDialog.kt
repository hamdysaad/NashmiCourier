package com.mnasat.nashmi.courier.presentation.dialog

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ClaimReponseDialogBinding

/**
 * Created by Shehab on 12/04/2019.
 */

const val CLAIM_SUCCESS = 1
const val CLAIM_FAILED = 2

class ClaimResponseDialog {
    var dialog: Dialog? = null
    var context: Context? = null


    var btnConfirm: Button? = null
    var tvStatus: TextView? = null
    var tvDescription: TextView? = null
    var ivStatus: ImageView? = null


    @SuppressLint("SetTextI18n")
    fun showDialog(
        activity: Activity?,
        type: Int,
        remaining: String?,
        amount: String?,
        errorString: String?,
        callback: () -> Unit
    ) {

        activity ?: return

        val binding = ClaimReponseDialogBinding.inflate(
            LayoutInflater.from(activity), null, false
        )

        dialog = Dialog(activity)
        context = activity
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(binding.root)

        dialog?.setCancelable(true)

        btnConfirm = dialog?.findViewById(R.id.btnConfirmClaim)
        tvStatus = dialog?.findViewById(R.id.tvStatus)
        tvDescription = dialog?.findViewById(R.id.tvDesc)
        ivStatus = dialog?.findViewById(R.id.ivSatus)


        btnConfirm?.setOnClickListener {
            dialog?.dismiss()
            callback.invoke()
        }


        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )


        when (type) {
            CLAIM_SUCCESS -> {
                binding.tvStatus.setTextColor(ContextCompat.getColor(activity, R.color.black))
                if (amount != null && remaining != null) {
                    binding.tvStatus.text = "${activity.getString(R.string.pending_request)} "
                    binding.tvDesc.text =
                        "${activity.getString(R.string.money_valid_for_withdrawal)} \n  ${
                            activity.getString(R.string.tranfer_amount)
                        } $amount"
                }
                binding.ivSatus.setImageResource(R.drawable.transaction_pending)
            }
            CLAIM_FAILED -> {
                binding.tvStatus.setTextColor(ContextCompat.getColor(activity, R.color.coral_red))
                binding.tvStatus.text = activity.getString(R.string.money_not_sent)
                binding.tvDesc.text =
                    errorString ?: activity.getString(R.string.check_account_number)
                binding.ivSatus.setImageResource(R.drawable.ic_claim_error)
            }
        }

        if (!dialog?.isShowing!!) dialog?.show()

    }


}
