package base.shgardi.basestructure.presentation.authentication.changepassword.setnewpassword

import android.os.Bundle
import androidx.core.view.isVisible
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.createPassword.CreateNewPasswordFragment
import base.shgardi.basestructure.utils.ClickUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SetNewPasswordFromChangeFragment : CreateNewPasswordFragment() {

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.SetNewPasswordForChangePassword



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

    override fun onPasswordCreated() {
        toast(getString(R.string.message_password_has_changed_successfully))
        requireActivity().finish()
    }


}