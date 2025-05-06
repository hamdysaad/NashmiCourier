package shgardi.finance.wallet.presentation.withdraw.bankaccount

import android.os.Bundle
import androidx.core.content.res.ResourcesCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.shgardi.basecore.presentation.bases.BaseActivity
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.ui.navigateUp
import base.coreresource.BaseColors
import base.coreresource.BaseDrawables
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.ActivityWithDrawBinding

@AndroidEntryPoint
class WithDrawActivity : BaseActivity<ActivityWithDrawBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_with_draw
    lateinit var nav: NavController

     var walletValue: Double = 0.0

    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun initUI(savedInstanceState: Bundle?) {
        super.init()
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.with_draw_host_container) as NavHostFragment
        nav = navHostFragment.findNavController()

        changeStartDestination()

        appBarConfiguration = AppBarConfiguration(
            topLevelDestinationIds = setOf(),
            fallbackOnNavigateUpListener = ::onSupportNavigateUp
        )
        binding.toolbar.setupWithNavController(nav, appBarConfiguration)
        navChangeListener()

    }

    private fun changeStartDestination() {
        walletValue =  intent?.getDoubleExtra("walletValue", 0.0)!!
        val navGraph = nav.navInflater.inflate(R.navigation.nav_withdraw)
        if (intent.getStringExtra("destination") == "StcFragment")
            navGraph.setStartDestination(R.id.stcWithDrawFragment)
        else
            navGraph.setStartDestination(R.id.selectedAccountFragment)


        nav.graph = navGraph
    }

    private fun navChangeListener() {
        nav.addOnDestinationChangedListener { _, destination, _ ->
            setupToolBar()
        }
    }

    private fun setupToolBar() {
        binding.toolbar.navigationIcon =
            ResourcesCompat.getDrawable(resources, BaseDrawables.arrow_donate_back, null)
        binding.toolbar.setNavigationIconTint(
            ResourcesCompat.getColor(
                resources,
                BaseColors.black,
                null
            )
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (nav.navigateUp())
            nav.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
        else {
            finish()
            false
        }
    }
}