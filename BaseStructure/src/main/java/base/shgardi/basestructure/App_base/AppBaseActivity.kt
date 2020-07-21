package base.shgardi.basestructure.App_base

import android.os.Bundle
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.AppBaseThemeActivity


abstract class AppBaseActivity<T: ViewDataBinding> : AppBaseThemeActivity<T>() {


    override fun init() {
        super.init()
        dialogLoading = SpotDialogLoading(this)
    }



}