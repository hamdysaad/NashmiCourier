package base.shgardi.basestructure.base.authentication.completeProfile.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.app_base.TWO_SECOND
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialogType.ACCOUNTED_CREATED
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialogType.CANT_CHANGE_PHONE_NUMBER
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialogType.CHANGE_PASSWORD
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialogType.CHANGE_PHONE_NUMBER
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialogType.LOG_IN
import pl.droidsonroids.gif.GifImageView

class AuthCustomDialog {

    var dialog: Dialog? = null
    var context: Context? = null
    var ivGif: GifImageView? = null
    var tvMessage: TextView? = null
    var ivChecked: ImageView? = null
    var tvPhoneIsRegistered: TextView? = null

    fun showDialog(activity: Activity, type: Int) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.custom_dialog_auth)
        dialog?.setCancelable(true)
        ivChecked = dialog?.findViewById(R.id.ivChecked)
        tvPhoneIsRegistered = dialog?.findViewById(R.id.tvPhoneIsRegistered)

        ivGif = dialog?.findViewById(R.id.ivGif)
        tvMessage = dialog?.findViewById(R.id.tvText)


        checkDialogType(type)

        Handler().postDelayed({
            dismissDialog()
        }, TWO_SECOND)

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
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
                tvMessage?.text = context?.getString(R.string.sign_in_sucess)
                ivGif?.setImageResource(R.drawable.login_with_password_gif)

            }
            CHANGE_PHONE_NUMBER -> {
                tvMessage?.text = context?.getString(R.string.phone_number_changed_successfully)
                ivGif?.setImageResource(R.drawable.change_phone_number_optimized)

            }
            CANT_CHANGE_PHONE_NUMBER -> {
                tvPhoneIsRegistered?.visibility = View.VISIBLE
                tvMessage?.text = context?.getString(R.string.cant_change_phone_number)
                tvMessage?.setTextColor(ContextCompat.getColor(context!!, R.color.flames))
                ivGif?.setImageResource(R.drawable.not_changed_phone_number_gif)
                ivChecked?.setImageResource(R.drawable.ic_error_red)
            }
            ACCOUNTED_CREATED -> {
                ivGif?.setImageResource(R.drawable.create_password_gif_optimized)
                tvMessage?.text = context?.getString(R.string.account_successfully_created)
            }
        }
    }

}


