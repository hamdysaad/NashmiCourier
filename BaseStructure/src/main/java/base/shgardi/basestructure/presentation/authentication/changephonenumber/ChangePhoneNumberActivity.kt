package base.shgardi.basestructure.presentation.authentication.changephonenumber

import android.os.Bundle
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.ActivityChangePhoneNumberBinding
import base.shgardi.basestructure.presentation.authentication.AuthenticationActivity

abstract class ChangePhoneNumberActivity :
    AuthenticationActivity<ActivityChangePhoneNumberBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_change_phone_number

    override fun initUI(savedInstanceState: Bundle?) {

    }


}