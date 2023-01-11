package base.shgardi.basestructure.base

import android.os.Bundle
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.app_base.AppBaseActivity


abstract class AppBaseThemeActivity<T: ViewDataBinding> : AppBaseActivity<T>() {


    override fun onCreate(savedInstanceState: Bundle?) {
       initTheme()

        super.onCreate(savedInstanceState)
    }

    open fun initTheme() {
//        ThemeHelper.initiateTheme(this)
//        LocaleHelper.onAttach(this)
    }


}