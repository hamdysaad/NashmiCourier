package com.mnasat.nashmi.courier.presentation.base

import android.os.Bundle
import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.navigation.NavOptions
import com.mnasat.nashmi.courier.R
import com.shgardi.basecore.presentation.bases.toolbar.TitleToolbarFragment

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