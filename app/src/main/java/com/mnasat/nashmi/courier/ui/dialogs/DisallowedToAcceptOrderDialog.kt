package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity

class DisallowedToAcceptOrderDialog {
    var mActivity: Activity? = null
    var dialog: Dialog? = null

    var goToWallet: Button? = null
    fun showDialog(activity: Activity , callback : (() -> Unit)? = null) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(R.layout.dialog_not_allowed_receive_orders_now)
        mActivity = activity
        //Setting the config for the dialog
        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.CENTER)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationPopUp)
        goToWallet = dialog?.findViewById(R.id.button_go_to_wallet)

        if (dialog?.isShowing == false)
            dialog?.show()
        //Handling the clickable button
        goToWallet?.setOnClickListener {
            //todo navigate to charge wallet
//            (activity as MainActivity).navController?.navigate(R.id.walletFragment)
            dialog!!.dismiss()
            callback?.invoke()
        }
    }
}
