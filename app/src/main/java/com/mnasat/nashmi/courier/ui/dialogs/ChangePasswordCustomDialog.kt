package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.InputType
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import androidx.constraintlayout.widget.Group
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.jakewharton.rxbinding.widget.RxTextView

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.utilis.FIREBASE_TOKEN
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.activity_create_password.*
import rx.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

/**
 * Created by Shehab on 12/04/2019.
 */

class ChangePasswordCustomDialog : View.OnClickListener {


    interface ChangePasswordListener {
        fun onChangePasswordDialogListener(changePasswordModel: ChangeUserPasswordModel)
    }

    var dialog: Dialog? = null
    private var tvCancel: TextView? = null
    private var etCurrentPassword: EditText? = null
    private var etNewPassword: EditText? = null
    private var etConfirmPassword: EditText? = null
    private var btnConfirm: Button? = null
    private var ivCurrentPasswordVisibility: ImageView? = null
    private var ivNewPasswordVisibility: ImageView? = null
    private var group: Group? = null
    private var isClicked = false
    var mListener: ChangePasswordListener? = null
    var context: Context? = null

    fun showDialog(activity: Activity, mListener: ChangePasswordListener) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.custom_dialog_change_password)
        dialog?.setCancelable(false)

        this.mListener = mListener

        tvCancel = dialog?.findViewById(R.id.tvCancel)
        etCurrentPassword = dialog?.findViewById(R.id.etCurrentPassword)
        etNewPassword = dialog?.findViewById(R.id.etNewPassword)
        etConfirmPassword = dialog?.findViewById(R.id.etConfirmPassword)
        ivCurrentPasswordVisibility = dialog?.findViewById(R.id.ivCurrentPasswordVisibility)
        ivNewPasswordVisibility = dialog?.findViewById(R.id.ivNewPasswordVisibility)
        btnConfirm = dialog?.findViewById(R.id.btnConfirm)
        group = dialog?.findViewById(R.id.group)


        checkTextValidity(etCurrentPassword!!, etNewPassword!!, etConfirmPassword!!)
        checkTextValidity(etNewPassword!!, etCurrentPassword!!, etConfirmPassword!!)
        checkTextValidity(etConfirmPassword!!, etNewPassword!!, etCurrentPassword!!)


        ivNewPasswordVisibility?.setOnClickListener(this)
        ivCurrentPasswordVisibility?.setOnClickListener(this)
        btnConfirm?.setOnClickListener(this)
        tvCancel?.setOnClickListener(this)

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog?.show()
    }

    fun dismissDialog() {
        dialog?.dismiss()
    }

    private fun checkTextValidity(editTextChanges: EditText, editText1: EditText, editText2: EditText) {
        RxTextView.textChanges(editTextChanges).debounce(0, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe {
                    when {
                        editTextChanges.text.toString().isNotEmpty()
                                && editText1.text.toString().isNotEmpty()
                                && editText2.text.toString().isNotEmpty() -> {
                            btnConfirm?.setBackgroundResource(R.drawable.active_btn_rounded_bg)

                        }
                        else -> {
                            btnConfirm?.setBackgroundResource(R.drawable.btn_confirm_inactive_bg)

                        }
                    }
                }
    }

    private fun setIcVisibilityIcon() {
        when {
            isClicked -> {
                isClicked = false
                ivCurrentPasswordVisibility?.setImageResource(R.drawable.ic_password_invisible)
                ivNewPasswordVisibility?.setImageResource(R.drawable.ic_password_invisible)
                etCurrentPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                etNewPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                etConfirmPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            else -> {
                isClicked = true
                ivCurrentPasswordVisibility?.setImageResource(R.drawable.ic_password_visible)
                ivNewPasswordVisibility?.setImageResource(R.drawable.ic_password_visible)
                etNewPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                etCurrentPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                etConfirmPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            }
        }
    }

    override fun onClick(v: View?) {
        when (v) {
            ivCurrentPasswordVisibility -> {
                setIcVisibilityIcon()
            }
            ivNewPasswordVisibility -> {
                setIcVisibilityIcon()
            }

            btnConfirm -> {
                if (etNewPassword?.text.toString().trim() != etConfirmPassword?.text.toString().trim()) {
                    YoYo.with(Techniques.Shake).duration(500).playOn(etNewPassword)
                    YoYo.with(Techniques.Shake).duration(500).playOn(etConfirmPassword)
                    doToast(context!!, context!!.getString(R.string.new_password_not_matching))
                    return
                }



                if (!NetworkingUtils.isNetworkConnected) {
                    Toast.makeText(context, context?.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    return
                }

                ChangeUserPasswordModel().apply {
                    currentPassword = etCurrentPassword?.text.toString().trim()
                    newPassword = etNewPassword?.text.toString().trim()
                    confirmPassword = etConfirmPassword?.text.toString().trim()
                    fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
                    mListener?.onChangePasswordDialogListener(this)

                }


            }
            tvCancel -> {
                dismissDialog()
            }
        }
    }

}
