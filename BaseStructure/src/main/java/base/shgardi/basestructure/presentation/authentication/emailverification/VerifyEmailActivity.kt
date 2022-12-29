package base.shgardi.basestructure.presentation.authentication.emailverification

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.databinding.ActivityVerifyEmailBinding

abstract class VerifyEmailActivity : AppBaseActivity<ActivityVerifyEmailBinding>() {
    lateinit var nav: NavController

    override val layoutRes: Int
        get() = R.layout.activity_verify_email

    var openOnEnterConfirmEmailScreen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        openOnEnterConfirmEmailScreen = intent.getBooleanExtra(OPEN_ON_ENTER_EMAIL_SCREEN, false)
        super.onCreate(savedInstanceState)
    }

    override fun initUI(savedInstanceState: Bundle?) {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_Container) as NavHostFragment
        nav = navHostFragment.findNavController()
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (nav.navigateUp())
            nav.navigateUp() || super.onSupportNavigateUp()
        else {
            closeVerifyEmailActivity()
            false
        }
    }

    abstract fun closeVerifyEmailActivity()

    companion object {
        const val OPEN_ON_ENTER_EMAIL_SCREEN = "openOnEnterEmailScreen"

        fun startIntent(
            context: Context,
            className: Class<*>,
            openOnEnterConfirmEmailScreen: Boolean = false
        ): Intent {
            return Intent(context, className).apply {
                putExtra(OPEN_ON_ENTER_EMAIL_SCREEN, openOnEnterConfirmEmailScreen)
            }
        }
    }


}