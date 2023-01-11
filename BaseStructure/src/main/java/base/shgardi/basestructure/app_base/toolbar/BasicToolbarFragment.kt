package base.shgardi.basestructure.app_base.toolbar


import android.view.View
import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.databinding.ToolbarLayoutBinding

abstract class BasicToolbarFragment<T : ViewDataBinding> : BaseToolbarFragment<T>() {

    private var toolbarLayoutBings: ToolbarLayoutBinding? = null

    @get:DrawableRes
    abstract val startIcon: Int?

    @get:DrawableRes
    abstract val endIcon: Int?

    @get:DrawableRes
    open val titleIcon: Int? = null

    abstract val title: String?

    override fun createToolbarView(): View? {

        toolbarLayoutBings =
            ToolBarView.create(
                context,
                startIcon,
                endIcon,
                titleIcon,
                title
            )

        toolbarLayoutBings?.startIcon?.setOnClickListener {
            onStartIconClick()
        }

        toolbarLayoutBings?.endIcon?.setOnClickListener {
            onEndIconClick()
        }
        return toolbarLayoutBings?.root

    }

    abstract fun onEndIconClick()

    abstract fun onStartIconClick()

}
