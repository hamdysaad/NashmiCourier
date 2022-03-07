package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityTermsAndConditionsBinding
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

        val from = listOf("- php_key", "- c_key", "- android_key", "- hacking_key")
        showList(from)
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
        vm.getGuaranteeConfiguration {
            when (it.status) {
                Status.SUCCESS -> {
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