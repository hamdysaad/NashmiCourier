package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import org.koin.androidx.viewmodel.ext.android.viewModel

abstract class BasePremiumProgramActivity<T : ViewDataBinding> : CourierAppBaseActivity<T>() {

    protected val vm: PremiumProgramVM by viewModel()

}