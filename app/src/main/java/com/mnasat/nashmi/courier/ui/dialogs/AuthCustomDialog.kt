package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.text.InputType
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import androidx.constraintlayout.widget.Group
import com.appizona.yehiahd.fastsave.FastSave
import com.jakewharton.rxbinding.widget.RxTextView

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.utilis.*
import pl.droidsonroids.gif.GifDrawable
import pl.droidsonroids.gif.GifImageView
import rx.android.schedulers.AndroidSchedulers
import java.lang.Exception
import java.util.concurrent.TimeUnit

/**
 * Created by Shehab on 12/04/2019.
 */


class AuthCustomDialog {

    var dialog: Dialog? = null
    var context: Context? = null
    var ivGif: GifImageView? = null
    var tvText: TextView? = null
    var tvPhoneIsRegistered: TextView? = null
    var ivChecked: ImageView? = null

    fun showDialog(activity: Activity, type: Int) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.custom_dialog_auth)
        dialog?.setCancelable(true)

        ivGif = dialog?.findViewById(R.id.ivGif)
        tvText = dialog?.findViewById(R.id.tvText)
        tvPhoneIsRegistered = dialog?.findViewById(R.id.tvPhoneIsRegistered)
        ivChecked = dialog?.findViewById(R.id.ivChecked)

        checkDialogType(type)

        Handler().postDelayed({
            dismissDialog()
        }, TWO_SECOND)

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        dialog?.show()
    }

    private fun dismissDialog() {
        try {
            dialog?.dismiss()
        } catch (e: Exception) {
        }
    }


    private fun checkDialogType(type: Int) {
        when (type) {
            CHANGE_PASSWORD -> {
                ivGif?.setImageResource(R.drawable.ic_change_password_gif)
            }
            LOG_IN -> {
                tvText?.text = context?.getString(R.string.sign_in_sucess)
                ivGif?.setImageResource(R.drawable.login_with_password_gif)

            }
            CHANGE_PHONE_NUMBER -> {
                tvText?.text = context?.getString(R.string.phone_number_changed_successfully)
                ivGif?.setImageResource(R.drawable.change_phone_number_optimized)

            }
            CANT_CHANGE_PHONE_NUMBER -> {
                tvPhoneIsRegistered?.visibility = View.VISIBLE
                tvText?.text = context?.getString(R.string.cant_change_phone_number)
                tvText?.setTextColor(ContextCompat.getColor(context!!, R.color.flames))
                ivGif?.setImageResource(R.drawable.not_changed_phone_number_gif)
                ivChecked?.setImageResource(R.drawable.ic_error_red)
            }
            ACCOUNTED_CREATED -> {
                ivGif?.setImageResource(R.drawable.create_password_gif_optimized)
                tvText?.text = context?.getString(R.string.account_successfully_created)
            }
        }
    }

}
