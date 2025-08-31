package com.mnasat.nashmi.courier.presentation.finance.loyalty

import android.os.Bundle
import androidx.core.content.res.ResourcesCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupWithNavController
import base.coreresource.BaseDrawables
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityLoyaltyBinding
import dagger.hilt.android.AndroidEntryPoint


/**
 *To configure the Navigation button to appear as an Up button for all destinations,
 *pass an empty set of destination IDs for your top-level destinations when building
 *your AppBarConfiguration. This can be useful if, for example, you have a second
 *activity that should display an Up button in the Toolbar on all destinations.
 *This allows the user to navigate back to the parent activity when there are no
 *other destinations on the back stack. You can use setFallbackOnNavigateUpListener()
 *to control the fallback behavior for when navigateUp() would otherwise do nothing,
 */
@AndroidEntryPoint
class LoyaltyActivity : BaseActivity<ActivityLoyaltyBinding>() {
    private lateinit var nav: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override val layoutRes: Int
        get() = R.layout.activity_loyalty

    override fun initUI(savedInstanceState: Bundle?) {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.fragment_host_container) as NavHostFragment
        nav = navHostFragment.findNavController()
        appBarConfiguration = AppBarConfiguration(
            topLevelDestinationIds = setOf(),
            fallbackOnNavigateUpListener = ::onSupportNavigateUp
        )
        binding.toolbar.apply {
            setupWithNavController(nav, appBarConfiguration)
        }
        navChangeListener()
    }

    private fun navChangeListener() {
        nav.addOnDestinationChangedListener { _, _, _ ->
            binding.toolbar.navigationIcon =
                ResourcesCompat.getDrawable(resources, BaseDrawables.arrow_donate_back, null)
            binding.toolbar.setNavigationIconTint(
                ResourcesCompat.getColor(
                    resources,
                    R.color.black,
                    null
                )
            )
        }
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