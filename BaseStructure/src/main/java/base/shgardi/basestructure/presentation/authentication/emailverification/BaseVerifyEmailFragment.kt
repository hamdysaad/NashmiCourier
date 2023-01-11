package base.shgardi.basestructure.presentation.authentication.emailverification

import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.app_base.AppBaseFragment

abstract class BaseVerifyEmailFragment<D : ViewDataBinding> : AppBaseFragment<D>() {


    fun requireVerifyEmailActivity(): VerifyEmailActivity {
        return requireActivity() as VerifyEmailActivity
    }
}