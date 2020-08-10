package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.claim_reponse_dialog.*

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


    @RequiresApi(Build.VERSION_CODES.M)
    fun showDialog(activity: Activity, type: Int, remaining: String?, amount: String?) {
        dialog = Dialog(activity)
        context = activity
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.claim_reponse_dialog)

        dialog?.setCancelable(true)

        btnConfirm = dialog?.findViewById(R.id.btnConfirmClaim)
        tvStatus = dialog?.findViewById(R.id.tvStatus)
        tvDescription = dialog?.findViewById(R.id.tvDesc)
        ivStatus = dialog?.findViewById(R.id.ivSatus)


        btnConfirm?.setOnClickListener {
            dialog?.dismiss()
        }


        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)


        when (type) {
            CLAIM_SUCCESS -> {
                try {
                    dialog?.tvStatus!!.setTextColor(ContextCompat.getColor(activity, R.color.olive_drape))
                } catch (e: Exception) {

                }
                if (amount != null && remaining != null) {
                    dialog?.tvStatus!!.text = "${activity.getString(R.string.money_sent)} $amount ${activity.getString(R.string.SAR)}"
//                    dialog?.tvDesc!!.text = "${activity.getString(R.string.money_valid_for_withdrawal)} $remaining ${activity.getString(R.string.SAR)}"
                }
                dialog?.ivSatus!!.setImageResource(R.drawable.claim_success)
            }
            CLAIM_FAILED -> {
                try {
                    dialog?.tvStatus!!.setTextColor(ContextCompat.getColor(activity, R.color.coral_red))
                } catch (e: Exception) {

                }
                dialog?.tvStatus!!.text = activity.getString(R.string.money_not_sent)
                dialog?.tvDesc!!.text = activity.getString(R.string.check_account_number)
                dialog?.ivSatus!!.setImageResource(R.drawable.claim_error)
            }
        }

        dialog?.show()

    }
}



