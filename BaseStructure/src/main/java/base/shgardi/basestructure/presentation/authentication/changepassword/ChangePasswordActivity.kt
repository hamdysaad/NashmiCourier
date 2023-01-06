package base.shgardi.basestructure.presentation.authentication.changepassword

import android.os.Bundle
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.databinding.ActivityChangePasswordBinding
import base.shgardi.basestructure.presentation.authentication.AuthenticationActivity

abstract class ChangePasswordActivity : AuthenticationActivity<ActivityChangePasswordBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_change_password

    override fun initUI(savedInstanceState: Bundle?) {

    }


}