package com.mnasat.nashmi.courier.presentation.dialog

import android.app.Activity
import android.app.Dialog
import android.app.Fragment
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.navigation.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.ClaimResponse
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.wallet.StcFragment
import com.mnasat.nashmi.courier.presentation.wallet.WalletActivity

class AvailableServicesDialog(val activity: Activity) {

    var dialog: Dialog? = null

    private var cl_ncb: ConstraintLayout? = null
    private var cl_stc: ConstraintLayout? = null
    private var btnConfirm: Button? = null
    private var radioButtonNcb: RadioButton? = null
    private var radioButtonStc: RadioButton? = null
    var context: Context? = null

    var textVat: TextView? = null

    init {
        init()
    }

    fun init() {
        dialog = BottomSheetDialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.layout_accounts)
        dialog?.setCancelable(true)


        cl_ncb = dialog?.findViewById(R.id.cl_ncb)
        cl_stc = dialog?.findViewById(R.id.cl_stc)
        btnConfirm = dialog?.findViewById(R.id.btnConfirmService)
        radioButtonNcb = dialog?.findViewById(R.id.radioButtonNcb)
        radioButtonStc = dialog?.findViewById(R.id.radioButtonStc)
        textVat = dialog?.findViewById(R.id.type_tip)

        radioButtonNcb?.setOnClickListener {
            cl_ncb?.performClick()
        }

        radioButtonStc?.setOnClickListener {
            cl_stc?.performClick()
        }

        cl_ncb?.setOnClickListener {
            radioButtonNcb?.isChecked = true
            radioButtonStc?.isChecked = false
            btnConfirm?.isEnabled = true
        }

        cl_stc?.setOnClickListener {
            radioButtonStc?.isChecked = true
            radioButtonNcb?.isChecked = false
            btnConfirm?.isEnabled = true
        }

        btnConfirm?.setOnClickListener {
//            if (radioButtonNcb?.isChecked == false && radioButtonStc?.isChecked == false) {
//                doToast(activity, activity?.getString(R.string.select_service))
//                return@setOnClickListener
//            }
            if (radioButtonNcb?.isChecked == true)
                (activity as WalletActivity).navController.navigate(R.id.accountDetailsFragment)

            if (radioButtonStc?.isChecked == true)
                (activity as WalletActivity).navController.navigate(R.id.stcFragment)

            dialog?.dismiss()

        }

        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

    }

    fun showDialog(ncb: ClaimResponse?, stc: ClaimResponse?) {
        if (ncb?.isAvailable == false)
            cl_ncb?.visibility = View.GONE
        if (stc?.isAvailable == false)
            cl_stc?.visibility = View.GONE

        textVat?.text = String.format(
            context?.getString(R.string.transaction_fee).orEmpty(),
            stc?.getFinalCommission()?.toString()?.plus("%")
        )

        if (dialog?.isShowing == true) return

        if (!activity.isFinishing)
            if (!dialog?.isShowing!!)
                dialog?.show()
    }
}