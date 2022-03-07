package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityPremiumProgramApplyBinding

class PremiumProgramApplyActivity :
    BasePremiumProgramActivity<ActivityPremiumProgramApplyBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_premium_program_apply

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()
    }

    private fun updateUI() {
        binding?.activity = this
        binding?.header?.activity = this
    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, PremiumProgramApplyActivity::class.java))
        }
    }
}