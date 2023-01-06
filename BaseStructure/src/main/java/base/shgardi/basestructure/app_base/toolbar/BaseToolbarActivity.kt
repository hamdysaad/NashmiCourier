package base.shgardi.basestructure.app_base.toolbar

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.databinding.BaseActivityToolbarBinding


abstract class BaseToolbarActivity<T : ViewDataBinding> : AppBaseActivity<T>() {

    override fun setActivityContentView(activity: AppCompatActivity) {
        val basToolbarBinding = DataBindingUtil.setContentView<BaseActivityToolbarBinding>(
            this,
            R.layout.base_activity_toolbar
        )
        basToolbarBinding.toolbarContainer.addView(createToolbarView())
        basToolbarBinding.toolbarContent.addView(createContent())
        basToolbarBinding?.executePendingBindings()
    }

    open fun createContent(): View? {
        binding = DataBindingUtil.bind(inflateLayout(layoutRes)!!)!!
        return binding.root
    }

    abstract fun createToolbarView(): View?


}