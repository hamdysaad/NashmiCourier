package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.os.Bundle
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import org.koin.androidx.viewmodel.ext.android.viewModel

abstract class BasePremiumProgramActivity<T : ViewDataBinding> : CourierAppBaseActivity<T>() {

    protected val vm: PremiumProgramVM by viewModel()

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        addErrorObserver()
    }

    private fun addErrorObserver() {
        vm.errorMsgLD.observe(this) { dataLayerError ->
            hideDialogLoading()

            dataLayerError?.getMessage(this)?.let { message ->
                ToastUtils.showErrorToast(this, message)
            }
        }
    }

}