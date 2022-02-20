package com.mnasat.nashmi.courier.presentation.base

import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.R

abstract class CourierBaseBackFragment<T : ViewDataBinding> : CourierBaseTitleToolbarFragment<T>() {


    override val startIcon: Int?
        get() = R.drawable.ic_back


    override val endIcon: Int?
        get() = null



}