package base.shgardi.basestructure.App_base.toolbar

import androidx.databinding.ViewDataBinding


abstract class BackToolbarActivity<T : ViewDataBinding> : BasicToolbarActivity<T>() {

    override val startIcon: Int?
        get() = null

    override val endIcon: Int?
        get() = null

    override fun onStartIconClick() {

    }

    override fun onEndIconClick() {

    }

}
