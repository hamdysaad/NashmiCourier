package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM

abstract class BasePremiumProgramActivity<T : ViewDataBinding> : CourierAppBaseActivity<T>() {


    protected val vm: PremiumProgramVM by viewModels()

    override fun initUI(savedInstanceState: Bundle?) {
        addErrorObserver()
    }

    private fun addErrorObserver() {
        vm.errorMsgLD.observe(this) { dataLayerError ->
            hideDialogLoading()
            dataLayerError?.getMessage(this)?.let { message ->
                ToastUtils.showErrorToast(this, message)
            }
            onBackPressed()
        }
    }

}