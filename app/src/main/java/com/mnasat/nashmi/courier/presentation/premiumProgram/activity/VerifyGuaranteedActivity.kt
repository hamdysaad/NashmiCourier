package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityVerifyGuaranteedBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.VerifyGuaranteedAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.GuaranteeConfigurationResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationItem
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumTerms
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.ShiftsFilterDialog

class VerifyGuaranteedActivity : BasePremiumProgramActivity<ActivityVerifyGuaranteedBinding>() {


    private var response: GuaranteeConfigurationResponse? = null
    var isMeetReuired = true
    override val layoutRes: Int
        get() = R.layout.activity_verify_guaranteed

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()

        getGuaranteeConfiguration()
    }

    private fun updateUI() {
        binding?.activity = this
        binding?.header?.activity = this
        binding?.item = response
        response?.guaranteeConfigurationItemList?.forEach {
            if (it.meetRequired == false) {
//                isMeetReuired = false
                return@forEach
            }
        }
        showGuarantees(response?.guaranteeConfigurationItemList)

    }

    fun next() {
        PremiumProgramApplyActivity.start(this)
    }

    private fun getGuaranteeConfiguration() {
        showDialogLoading()
        vm.getGuaranteeConfiguration { resource ->
            hideDialogLoading()
            when (resource.status) {
                Status.SUCCESS -> {
                    response = resource.data as GuaranteeConfigurationResponse
                    vm.guaranteesConfigs.value =
                        response?.guaranteeConfigurationItemList?.map { it.getUiStr() }
                    updateUI()
                }
                Status.ERROR -> {
                }
                else -> {
                }
            }
        }
    }

    private fun showGuarantees(items: List<GuaranteeConfigurationItem>?) {
        val adapter = VerifyGuaranteedAdapter(this, items)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        binding?.rv.apply {
            this?.layoutManager = layoutManager
            this?.adapter = adapter
        }

    }

    fun onClickInfo() {
        DialogPremiumTerms().showDialog(
            this,
            response?.guaranteeConfigurationItemList?.map { it.getUiStr() }) {}

        //ShiftsFilterDialog(this).showDialog {}
    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, VerifyGuaranteedActivity::class.java))
        }
    }
}