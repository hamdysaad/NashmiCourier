package base.shgardi.basestructure.presentation.authentication

import android.os.Bundle
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.ActivityAuthenticationBinding

abstract class LoginAndSignupActivity : AuthenticationActivity<ActivityAuthenticationBinding>() , AuthenticationInteraction{

    override val layoutRes: Int
        get() = R.layout.activity_authentication

    override fun initUI(savedInstanceState: Bundle?) {}

    override fun logout(triggerLogoutAPI: Boolean) {}

    override fun setAuthenticationInteraction(authenticationInteraction: AuthenticationInteraction?) {}

    companion object {
       const val IS_BOTTOM_SHEET_VIEW = "isBottomSheetView"
       const val OPEN_ON_SCREEN = "open-on-screen"
       const val PHONE_NUMBER = "phone-number"
    }
}