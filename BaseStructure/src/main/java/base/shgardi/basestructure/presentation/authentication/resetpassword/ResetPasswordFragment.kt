package base.shgardi.basestructure.presentation.authentication.resetpassword

import android.os.Bundle
import androidx.core.view.isVisible
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.createPassword.CreateNewPasswordFragment
import base.shgardi.basestructure.utils.ClickUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ResetPasswordFragment : CreateNewPasswordFragment() {

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.ResetPassword

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        binding.btnSignOut.isVisible = false
    }

    override fun onBtnConfirmClicked() {
        ClickUtils.canClick {
            val password = binding.etEnterPassword.text.toString().trim()
            val confirmPass = binding.etConfPass.text.toString().trim()
            viewModel.resetPassword(password, confirmPass)
        }
    }

}