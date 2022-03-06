package com.mnasat.nashmi.courier.presentation.premiumProgram

import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import org.koin.androidx.viewmodel.ext.android.viewModel

abstract class BasePremiumProgramActivity<T : ViewDataBinding> : CourierAppBaseActivity<T>() {

    protected val vm: PremiumProgramVM by viewModel()

}