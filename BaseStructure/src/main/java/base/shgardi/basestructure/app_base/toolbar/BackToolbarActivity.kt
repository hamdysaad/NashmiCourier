package base.shgardi.basestructure.app_base.toolbar

import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.R


abstract class BackToolbarActivity<T : ViewDataBinding> : BasicToolbarActivity<T>() {

    override val startIcon: Int?
        get() =  R.drawable.arrow_donate_back

    override val endIcon: Int?
        get() = null

    override fun onStartIconClick() {
        onBackPressed()
    }

    override fun onEndIconClick() {

    }

}
