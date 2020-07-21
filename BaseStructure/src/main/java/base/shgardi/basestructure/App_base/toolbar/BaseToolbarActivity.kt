package base.shgardi.basestructure.App_base.toolbar

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.App_base.AppBaseActivity
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.AppBaseThemeActivity
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.databinding.BaseActivityToolbarBinding


abstract class BaseToolbarActivity<T : ViewDataBinding> : AppBaseActivity<T>() {

    override fun setActivityContentView(activity: AppCompatActivity) {
       val basToolbarBinding = DataBindingUtil.setContentView<BaseActivityToolbarBinding>(this , R.layout.base_activity_toolbar)
        basToolbarBinding.toolbarContainer.addView(createToolbarView())
        basToolbarBinding.toolbarContent.addView(createContent())
        basToolbarBinding?.executePendingBindings()
    }

    open fun createContent(): View? {
        binding = inflateLayout(layoutRes)?.let { DataBindingUtil.bind(it) }
        return  binding?.root
    }

    abstract fun createToolbarView(): View?


}