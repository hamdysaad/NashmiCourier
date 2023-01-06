package base.shgardi.basestructure.presentation.authentication

import android.content.Intent
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.app_base.AppBaseFragment
import base.shgardi.basestructure.app_base.LocalizationUtils
import base.shgardi.basestructure.data.identity.UserType

abstract class BaseAuthenticationFragment<V : ViewDataBinding> : AppBaseFragment<V>() {

    abstract val authScreenName: AuthScreenName

    protected fun userType(): Int {
        return (requireActivity() as AuthenticationUserType).getUserType()
    }

    protected fun <R> doWhenUserType(user: () -> R, courier: () -> R): R {
        return when (userType()) {
            UserType.USER.typeId -> user.invoke()
            UserType.DRIVER.typeId -> courier.invoke()
            else -> throw  Exception("undefined user type")
        }
    }

    protected fun doIfCourier(courier: () -> Unit) {
        if (userType() == UserType.DRIVER.typeId)
            courier.invoke()
    }

    protected fun doIfUser(user: () -> Unit) {
        if (userType() == UserType.USER.typeId)
            user.invoke()
    }

    protected fun changeLanguage() {
        LocalizationUtils.changeAppLang(activity?.baseContext!!)
    }

    protected fun restartOnSameScreen() {
        restartOnSameScreen(requireActivity().intent)
    }

    protected fun restartOnSameScreen(intent: Intent) {
        activity?.finish()
        startActivity(intent.apply {
            putExtra(LoginAndSignupActivity.OPEN_ON_SCREEN, authScreenName)
        })
    }

}