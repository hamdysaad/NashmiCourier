package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityTermsAndConditionsBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.TermsAndConditionsAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.GuaranteeConfigurationResponse


class TermsAndConditionsPremiumActivity : BasePremiumProgramActivity<ActivityTermsAndConditionsBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_terms_and_conditions

    override fun initUI(savedInstanceState: Bundle?) {

        getGuaranteeConfiguration()
        updateUI()
    }

    private fun updateUI() {
        binding?.activity = this
        binding?.header?.activity = this

        vm.guaranteesConfigs.observe(this, Observer {
            showTermsList(it)
        })
    }

    private fun showTermsList(items: List<String>) {
        val adapter = TermsAndConditionsAdapter(this, items)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        binding?.rv.apply {
            this?.layoutManager = layoutManager
            this?.adapter = adapter
        }
    }

    fun next() {
        VerifyGuaranteedActivity.start(this)
    }

    private fun getGuaranteeConfiguration() {
        showDialogLoading()
        vm.getGuaranteeConfiguration { resource ->
            hideDialogLoading()
            when (resource.status) {
                Status.SUCCESS -> {
                    val response = resource.data as GuaranteeConfigurationResponse
                    vm.guaranteesConfigs.value = response.guaranteeConfigurationItemList?.map { it.getUiStr() }
                }
                Status.ERROR -> {
                }
                else -> {
                }
            }
        }
    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, TermsAndConditionsPremiumActivity::class.java))
        }
    }

}