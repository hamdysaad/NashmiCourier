package base.shgardi.basestructure.base

import android.os.Bundle
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.R


abstract class AppBaseThemeActivity<T: ViewDataBinding> : BaseActivity<T>() {


    override val yesString: Int?
        get() = R.string.yes


    override val noString: Int?
        get() = R.string.no


    override val okString: Int?
        get() = R.string.ok


    override fun onCreate(savedInstanceState: Bundle?) {
       initTheme()

        super.onCreate(savedInstanceState)
    }

    open fun initTheme() {
        ThemeHelper.initiateTheme(this)
    }


}