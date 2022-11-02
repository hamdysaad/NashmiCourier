package com.mnasat.nashmi.courier.presentation.wallet.chargewallet

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.viewModels
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.doToast
import base.shgardi.basestructure.wallet.charge_wallet.AbstractChargeWalletActivity
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.WalletConfigurationResponse
import com.mnasat.nashmi.courier.presentation.wallet.CourierWalletViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourierChargeWalletActivity : AbstractChargeWalletActivity() {

    override val schema: String
        get() = getString(R.string.courierSchemaCallback)

    private val walletViewModel by viewModels<CourierWalletViewModel>()

    override fun onSubmitClick() {
        walletViewModel.getWalletConfigurations().observe(this) {
            when (it.status) {
                Status.SUCCESS -> {
                    hideDialogLoading()
                    handleUserChargeValue(it.data)
                }
                Status.LOADING -> showDialogLoading()
                Status.ERROR -> {
                    hideDialogLoading()
                    doToast(this, getString(R.string.anErrorOccured), Toast.LENGTH_LONG)
                }
                else -> hideDialogLoading()


            }
        }
    }

    private fun handleUserChargeValue(walletRang: WalletConfigurationResponse?) {
        walletRang ?: return
        val userAmount = super.chargeWalletVM.amount
        if (userAmount == null || userAmount.trim() == "")
            YoYo.with(Techniques.Shake).duration(500).playOn(binding?.amountET)
        else {
            if (userAmount.toFloat() in walletRang.minimumAmount.toFloat()..walletRang.maximumAmount.toFloat())
                super.onSubmitClick()
            else
                showErrorMsgDialog(
                    String.format(
                        getString(R.string.wallet_range),
                        walletRang.minimumAmount,
                        walletRang.maximumAmount
                    )
                )
        }
    }

    companion object {

        fun startChargeWallet(context: Context?) {
            context?.startActivity(Intent(context, CourierChargeWalletActivity::class.java))
        }

        fun startActivityForResult(
            context: Context?,
            startForResult: ActivityResultLauncher<Intent>?
        ) {
            startForResult?.launch(Intent(context, CourierChargeWalletActivity::class.java))
        }
    }

    override fun initUI(savedInstanceState: Bundle?) {
        walletViewModel.getWalletConfigurations().observe(this) {
            if (it.status == Status.SUCCESS)
                binding?.amountET?.hint = String.format(
                    getString(R.string.wallet_range),
                    it.data?.minimumAmount,
                    it.data?.maximumAmount
                )
        }
        super.initUI(savedInstanceState)
    }


}