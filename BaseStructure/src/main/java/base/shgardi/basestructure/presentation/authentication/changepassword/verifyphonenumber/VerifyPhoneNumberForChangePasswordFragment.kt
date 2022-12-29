package base.shgardi.basestructure.presentation.authentication.changepassword.verifyphonenumber

import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.VerifyPhoneNumberFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VerifyPhoneNumberForChangePasswordFragment : VerifyPhoneNumberFragment() {

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.VerifyPhoneNumberForChangePassword


    override fun onVerificationSuccess() {
        findNavController().navigate(VerifyPhoneNumberForChangePasswordFragmentDirections.actionVerifyPhoneNumberForChangePasswordToSetNewPasswordFragment())
    }
}