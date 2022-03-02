package com.mnasat.nashmi.courier.presentation.base

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.databinding.ViewDataBinding
import androidx.navigation.NavOptions
import base.shgardi.basestructure.app_base.toolbar.TitleToolbarFragment
import base.shgardi.basestructure.localization.LocaleHelper
import com.mnasat.nashmi.courier.R

abstract class CourierBaseTitleToolbarFragment<T : ViewDataBinding> : TitleToolbarFragment<T>() {

    protected lateinit var navOptions: NavOptions


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.nothing)
                .setExitAnim(R.anim.nothing)
                .setPopEnterAnim(R.anim.nothing)
                .setPopExitAnim(R.anim.nothing)
                .build()
    }

}