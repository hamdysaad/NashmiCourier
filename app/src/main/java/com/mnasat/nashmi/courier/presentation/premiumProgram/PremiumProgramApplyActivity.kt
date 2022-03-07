package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityPremiumProgramApplyBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumRegionSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion
import com.mnasat.nashmi.courier.presentation.utiles.doToast

class PremiumProgramApplyActivity :
    BasePremiumProgramActivity<ActivityPremiumProgramApplyBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_premium_program_apply

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()

        getGovernment()

        getCities()
    }

    private fun getGovernment() {
        vm.getGovernment {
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

    private fun getCities(governmentId: Int = 3) {
        vm.getCities(governmentId) {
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