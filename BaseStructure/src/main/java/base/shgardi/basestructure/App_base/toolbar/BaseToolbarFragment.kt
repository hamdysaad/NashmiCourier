package base.shgardi.basestructure.App_base.toolbar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.App_base.AppBaseFragment
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.BaseActivityToolbarBinding


abstract class BaseToolbarFragment<T : ViewDataBinding> : AppBaseFragment<T>() {


    private var basToolbarBinding: BaseActivityToolbarBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle? ): View? {

        basToolbarBinding = inflateLayout(R.layout.base_activity_toolbar)?.let {
            DataBindingUtil.bind<BaseActivityToolbarBinding>(it)?.let { baseBinding ->
                baseBinding.toolbarContainer.addView(createToolbarView())
                baseBinding.toolbarContent.addView(
                    super.onCreateView(
                        inflater,
                        container,
                        savedInstanceState
                    )
                )
                baseBinding
            }
        }

        return basToolbarBinding?.root
    }


    abstract fun createToolbarView(): View?


}