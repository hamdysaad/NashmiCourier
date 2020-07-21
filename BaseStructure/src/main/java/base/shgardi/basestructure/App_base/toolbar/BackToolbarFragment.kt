package base.shgardi.basestructure.App_base.toolbar

import android.view.View
import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.BackToolbarLayoutBinding


abstract class BackToolbarFragment<T : ViewDataBinding> : BaseToolbarFragment<T>() {

    private var backToolbarLayoutBings: BackToolbarLayoutBinding? = null

    @get:DrawableRes
    open val startIcon: Int? = null

    @get:DrawableRes
    open val endIcon: Int? =  R.drawable.ic_back

    @get:DrawableRes
    open val titleIcon: Int? = null

    abstract val title: String?

    open fun onStartIconClick() {}

    open fun onEndIconClick() {
        activity?.onBackPressed()
    }

    override fun createToolbarView(): View? {
        backToolbarLayoutBings =
            BackToolBarView.create(
                context,
                startIcon,
                endIcon,
                titleIcon,
                title
            )

        backToolbarLayoutBings?.startIcon?.setOnClickListener {
            onStartIconClick()
        }

        backToolbarLayoutBings?.endIcon?.setOnClickListener {
            onEndIconClick()
        }
        return backToolbarLayoutBings?.root
    }

}
