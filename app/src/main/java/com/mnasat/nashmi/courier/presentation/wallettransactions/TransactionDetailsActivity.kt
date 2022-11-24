package com.mnasat.nashmi.courier.presentation.wallettransactions

import android.os.Bundle
import android.util.Log
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityTransactionDetailsBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.utiles.ARG_TRANASCTION_DETAILS
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.CourierItemTransactionHistory
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TransactionDetailsActivity : CourierAppBaseActivity<ActivityTransactionDetailsBinding>() {
    private lateinit var transactionCourier: CourierItemTransactionHistory

    override val layoutRes: Int
        get() = R.layout.activity_transaction_details

    override fun initUI(savedInstanceState: Bundle?) {
        try {
            val transactionExtra =
                intent.getParcelableExtra<CourierItemTransactionHistory>(ARG_TRANASCTION_DETAILS)
            if (transactionExtra == null) {
                ToastUtils.showErrorToast(this, getString(R.string.anErrorOccured))
                onBackPressed()
                return
            } else {
                binding.itemUiState = transactionExtra
                Log.e("initUI", "initUI: "+transactionExtra.getTransactionDesc())
                binding.ivIconTransactionDetails.setImageResource(transactionExtra.getTransactionTypeIcon())
            }
            transactionCourier = transactionExtra


        } catch (e: Exception) {
            e.printStackTrace()
            ToastUtils.showErrorToast(this, getString(R.string.anErrorOccured))
            onBackPressed()
            return
        }
        binding.ibBackHeaderTransactionDetails.setOnClickListener { onBackPressed() }
    }
}
