package base.shgardi.basestructure.app_base.toolbar

import android.view.View
import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.BackToolbarLayoutBinding


abstract class BackToolbarFragment<T : ViewDataBinding> : BaseToolbarFragment<T>() {

    private var backToolbarLayoutBings: BackToolbarLayoutBinding? = null

    @get:DrawableRes
    open val startIcon: Int? = R.drawable.arrow_donate_back

    @get:DrawableRes
    open val endIcon: Int? = null

    @get:DrawableRes
    open val titleIcon: Int? = null

    abstract val title: String?

    open val titleBold: Boolean = false

    open fun onStartIconClick() {
        activity?.onBackPressed()
    }

    open fun onEndIconClick() {

    }

    override fun createToolbarView(): View? {
        backToolbarLayoutBings =
            BackToolBarView.create(
                context,
                startIcon,
                endIcon,
                titleIcon,
                title, titleBold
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
