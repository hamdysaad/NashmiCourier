package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import androidx.recyclerview.widget.LinearLayoutManager
import base.coreresource.BaseColors
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityVerifyGuaranteedBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.VerifyGuaranteedAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.GuaranteeConfigurationResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.GuaranteeConfigurationType
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationItem
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumTerms
import com.shgardi.network.NetworkResource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VerifyGuaranteedActivity : BasePremiumProgramActivity<ActivityVerifyGuaranteedBinding>() {


    private var response: GuaranteeConfigurationResponse? = null
    var isMeetReuired = true
    override val layoutRes: Int
        get() = R.layout.activity_verify_guaranteed

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        updateUI()

        getGuaranteeConfiguration()
    }

    private fun updateUI() {
        binding?.activity = this
        binding?.header?.activity = this
        binding?.item = response
        response?.guaranteeConfigurationItemList?.forEach {
            if (it.meetRequired == false) {
                isMeetReuired = false
                return@forEach
            }

        }

        showGuarantees(response?.guaranteeConfigurationItemList)

        if (isMeetReuired)
            binding?.btnApply?.backgroundTintList =
                AppCompatResources.getColorStateList(
                    this,
                    BaseColors.outrageous_orange
                ) else binding?.btnApply?.backgroundTintList =
            AppCompatResources.getColorStateList(
                this,
                R.color.dimmed_gray
            )

    }

    fun next() {
        val numberOfDays =
            response?.guaranteeConfigurationItemList?.firstOrNull {
                it.guaranteeConfigurationType == GuaranteeConfigurationType.NUMBER_OF_DAYS.type
            }?.value
        PremiumProgramApplyActivity.start(this, numberOfDays)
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
            response?.guaranteeConfigurationItemList ?: emptyList()
        )

    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, VerifyGuaranteedActivity::class.java))
        }
    }
}