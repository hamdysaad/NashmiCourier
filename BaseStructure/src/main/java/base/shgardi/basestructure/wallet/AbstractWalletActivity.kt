package base.shgardi.basestructure.wallet

import android.os.Bundle
import androidx.databinding.ViewDataBinding
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.BaseActivity


abstract class AbstractWalletActivity : BaseActivity<ViewDataBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_wallet
    lateinit var navController: NavController

    override fun initUI(savedInstanceState: Bundle?) {
        super.init()
        val navHost = supportFragmentManager.findFragmentById(R.id.wallet_host_container) as NavHostFragment
        navController = navHost.navController
    }



    abstract val userType: Int
    abstract fun openWithdraw()
    abstract fun openVerifyEmail()

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}