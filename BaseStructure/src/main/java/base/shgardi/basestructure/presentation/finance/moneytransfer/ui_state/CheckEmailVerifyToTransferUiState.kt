package base.shgardi.basestructure.presentation.finance.moneytransfer.ui_state

import android.content.Context
import androidx.databinding.Bindable
import base.shgardi.basestructure.BR
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

class CheckEmailVerifyToTransferUiState(val context: Context) : BaseUiState() {


    @Bindable
    var emailValidation: Boolean? = true

    @Bindable
    var userEmail: String? = ""


    @Bindable
    var confirmBtnTxt: String? = ""

    @Bindable
    var hintLabelTxt: String? = ""

    fun updateEmailValidation(isVerify: Boolean?) {
        emailValidation = isVerify

        confirmBtnTxt =
                when {
                    userEmail.isNullOrEmpty() -> context.getString(R.string.add_email_to_verify)
                    isVerify == true -> context.getString(
                            R.string.send
                    )
                    else -> context.getString(R.string.verify)
                }

        hintLabelTxt = when {
            userEmail.isNullOrEmpty() -> context.getString(R.string.email_need_to_verify)
            else -> context.getString(R.string.email_not_verify)
        }

        notifyPropertyChanged(BR.hintLabelTxt)
        notifyPropertyChanged(BR.emailValidation)
        notifyPropertyChanged(BR.confirmBtnTxt)
    }


    fun updateUserEmail(mail: String?) {
        userEmail = mail
       notifyPropertyChanged(BR.userEmail)
    }
}