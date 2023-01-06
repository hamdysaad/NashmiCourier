package base.shgardi.basestructure.app_base.toolbar


import android.view.View
import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.databinding.BackToolbarLayoutBinding

abstract class BasicToolbarActivity<T : ViewDataBinding> : BaseToolbarActivity<T>() {

    private var toolbarLayoutBings: BackToolbarLayoutBinding? = null

    @get:DrawableRes
    open val startIcon: Int? = null

    @get:DrawableRes
    open val endIcon: Int? = null

    @get:DrawableRes
    open val titleIcon: Int? = null

    open val titleBold: Boolean = false

    open var toolBarTitle: String? = null
        set(value) {
            field = value
            toolbarLayoutBings?.title = field
        }

    open val isToolbarHidden = false

    override fun createToolbarView(): View? {

        toolbarLayoutBings =
            BackToolBarView.create(
                this,
                startIcon,
                endIcon,
                titleIcon,
                toolBarTitle,
                titleBold
            )

        toolbarLayoutBings?.startIcon?.setOnClickListener {
            onStartIconClick()
        }

        toolbarLayoutBings?.endIcon?.setOnClickListener {
            onEndIconClick()
        }

        return toolbarLayoutBings?.root
    }


    open fun onEndIconClick() {}

    open fun onStartIconClick() {}


}
