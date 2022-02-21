package com.mnasat.nashmi.courier.presentation.wallet.chargewallet

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.doToast
import base.shgardi.basestructure.wallet.charge_wallet.AbstractChargeWalletActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.WalletConfigurationResponse
import com.mnasat.nashmi.courier.presentation.wallet.WalletViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class CourierChargeWalletActivity : AbstractChargeWalletActivity() {

    override val schema: String
        get() = getString(R.string.courierSchemaCallback)

    private val walletViewModel by viewModel<WalletViewModel>()

    override fun onSubmitClick() {
        walletViewModel.getWalletConfigurations().observe(this, {
            when (it.status) {
                Status.SUCCESS -> {
                    hideDialogLoading()
                    handleUserChargeValue(it.data)
                }
                Status.LOADING -> showDialogLoading()
                else -> {
                    hideDialogLoading()
                    doToast(this, getString(R.string.anErrorOccured),Toast.LENGTH_LONG)
                }
            }
        })
    }

    private fun handleUserChargeValue(walletRang: WalletConfigurationResponse?) {
        walletRang ?: return
        val userAmount = super.chargeWalletVM.amount?.toFloat()
        if (userAmount ?: 0f in walletRang.minimumAmount.toFloat()..walletRang.maximumAmount.toFloat())
            super.onSubmitClick()
        else
            showErrorMsgDialog(String.format(getString(R.string.wallet_range), walletRang.minimumAmount, walletRang.maximumAmount))
    }

    companion object{


        fun startChargeWallet(context: Context?){

            context?.startActivity(Intent(context , CourierChargeWalletActivity::class.java))

        }
    }

    override fun initUI(savedInstanceState: Bundle?) {
        binding?.amountET?.hint = getString(R.string.wallet_charge_hint)
        super.initUI(savedInstanceState)
    }


}