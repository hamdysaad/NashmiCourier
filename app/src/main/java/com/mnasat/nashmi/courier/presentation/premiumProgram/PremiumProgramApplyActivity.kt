package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityPremiumProgramApplyBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumRegionSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion

class PremiumProgramApplyActivity :
    BasePremiumProgramActivity<ActivityPremiumProgramApplyBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_premium_program_apply

    override fun initUI(savedInstanceState: Bundle?) {
        updateUI()
    }

    fun openGovernmentDialog() {
        DialogPremiumRegionSelection().showDialog(this, BaseRegion.getList())
    }

    private fun updateUI() {
        binding?.activity = this
    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, PremiumProgramApplyActivity::class.java))
        }
    }
}