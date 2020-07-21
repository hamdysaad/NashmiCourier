package base.shgardi.basestructure.App_base.sidemenu

import android.os.Bundle
import androidx.annotation.MenuRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.AppBaseThemeActivity
import base.shgardi.basestructure.databinding.ActivitySideMenuBinding

abstract class BaseSideMenuActivity : AppBaseThemeActivity<ActivitySideMenuBinding>() {


    override val layoutRes: Int
        get() = R.layout.activity_side_menu


    @get:MenuRes
    abstract val menuRes : Int


    override fun initUI(savedInstanceState: Bundle?) {


        binding?.navView?.let { nav ->
            nav.menu.clear()
            nav.inflateMenu(menuRes)
            nav.invalidate()

        }

    }

}