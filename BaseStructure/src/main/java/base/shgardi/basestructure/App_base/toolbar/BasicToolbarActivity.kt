package base.shgardi.basestructure.App_base.toolbar


import android.view.View
import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.databinding.ToolbarLayoutBinding

abstract class BasicToolbarActivity<T : ViewDataBinding> : BaseToolbarActivity<T>() {

    private var toolbarLayoutBings: ToolbarLayoutBinding? = null

    @get:DrawableRes
    open val startIcon: Int? = null

    @get:DrawableRes
    open val endIcon: Int? = null

    @get:DrawableRes
    open val titleIcon: Int? = null

    open var title: String? = null
            set(value) {
                field = value
                toolbarLayoutBings?.title = field
            }

    open val isToolbarHidden = false

    override fun createToolbarView(): View? {

        toolbarLayoutBings =
            ToolBarView.create(
                this,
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


    open fun onEndIconClick(){}

    open  fun onStartIconClick(){}






}
