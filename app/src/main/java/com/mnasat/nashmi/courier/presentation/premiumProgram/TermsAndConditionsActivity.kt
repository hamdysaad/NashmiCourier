package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityTermsAndConditionsBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumDone
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import kotlinx.android.synthetic.main.activity_terms_and_conditions.*


class TermsAndConditionsActivity : BasePremiumProgramActivity<ActivityTermsAndConditionsBinding>() {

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
            showList(it)
        })
    }

    private fun showList(items: List<String>) {
        val arrayAdapter =
            ArrayAdapter(this, R.layout.item_terms_and_conditions, R.id.tv, items)
        lv.adapter = arrayAdapter
    }

    fun next() {
        VerifyGuaranteedActivity.start(this)
    }

    private fun getGuaranteeConfiguration() {
        val listConfigs = mutableListOf<String>()
        showDialogLoading()
        vm.getGuaranteeConfiguration { resource ->
            hideDialogLoading()
            when (resource.status) {
                Status.SUCCESS -> {
                    val response = resource.data as GuaranteeConfigurationResponse
                    response.guaranteeConfigurationItem?.forEach {
                        //set GuaranteeConfigurations
                        if (getAppLanguage() == "en")
                            it.name?.en?.let { it1 -> listConfigs.add("- ".plus(it1)) }
                        else
                            it.name?.ar?.let { it1 -> listConfigs.add("- ".plus(it1)) }
                    }
                    vm.guaranteesConfigs.value = listConfigs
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
            context.startActivity(Intent(context, TermsAndConditionsActivity::class.java))
        }
    }

}