package base.shgardi.basestructure.App_base.toolbar

import androidx.databinding.ViewDataBinding


abstract class TitleToolbarFragment<T : ViewDataBinding> : BasicToolbarFragment<T>() {

    override val startIcon: Int?
        get() = null

    override val endIcon: Int?
        get() = null

    override fun onStartIconClick() {
        activity?.onBackPressed()
    }

    override fun onEndIconClick() {}

}
