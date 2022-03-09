package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityVerifyGuaranteedBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.VerifyGuaranteedAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.apply.PremiumProgramApplyActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationItem
import kotlinx.android.synthetic.main.activity_verify_guaranteed.*

class VerifyGuaranteedActivity : BasePremiumProgramActivity<ActivityVerifyGuaranteedBinding>() {


    override val layoutRes: Int
        get() = R.layout.activity_verify_guaranteed

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()
    }

    private fun updateUI() {
        binding?.activity = this
        binding?.header?.activity = this
        val response = vm.repo.response

        if (response?.isMeetRequired() == true) btnApply.visibility =
            View.VISIBLE else btnApplyDisabled.visibility = View.VISIBLE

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

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, VerifyGuaranteedActivity::class.java))
        }
    }
}