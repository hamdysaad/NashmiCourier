package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityVerifyGuaranteedBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.VerifyGuaranteedAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationItem

class VerifyGuaranteedActivity : BasePremiumProgramActivity<ActivityVerifyGuaranteedBinding>() {


    var isMeetReuired = true
    override val layoutRes: Int
        get() = R.layout.activity_verify_guaranteed

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()
    }

    private fun updateUI() {
        val response = vm.repo.response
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

    private fun showGuarantees(items: List<GuaranteeConfigurationItem>?) {
        val adapter = VerifyGuaranteedAdapter(this, items)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        binding?.rv.apply {
            this?.layoutManager = layoutManager
            this?.adapter = adapter
        }

    }

    fun onClickInfo() {

    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, VerifyGuaranteedActivity::class.java))
        }
    }
}