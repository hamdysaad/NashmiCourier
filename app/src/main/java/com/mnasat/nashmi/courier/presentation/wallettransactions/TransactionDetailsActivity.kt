package com.mnasat.nashmi.courier.presentation.wallettransactions

import android.os.Bundle
import android.util.Log
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityTransactionDetailsBinding
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.models.TransactionItem
import com.mnasat.nashmi.courier.presentation.models.TransactionType
import com.mnasat.nashmi.courier.presentation.utiles.ARG_TRANASCTION_DETAILS
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.formattingDateAndTime
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.ItemTransactionHistory
import kotlinx.android.synthetic.main.activity_transaction_details.*

class TransactionDetailsActivity : AppBaseActivity<ActivityTransactionDetailsBinding>() {
    private lateinit var transaction: ItemTransactionHistory

    override val layoutRes: Int
        get() = R.layout.activity_transaction_details

    override fun initUI(savedInstanceState: Bundle?) {
        try {
            val transactionExtra =
                intent.getParcelableExtra<ItemTransactionHistory>(ARG_TRANASCTION_DETAILS)
            if (transactionExtra == null) {
                ToastUtils.showErrorToast(this, getString(R.string.anErrorOccured))
                onBackPressed()
                return
            } else {
                binding.itemUiState = transactionExtra
                Log.e("initUI", "initUI: "+transactionExtra.getTransactionDesc())
                binding.ivIconTransactionDetails.setImageResource(transactionExtra.getTransactionTypeIcon())
            }
            transaction = transactionExtra


        } catch (e: Exception) {
            e.printStackTrace()
            ToastUtils.showErrorToast(this, getString(R.string.anErrorOccured))
            onBackPressed()
            return
        }
        binding.ibBackHeaderTransactionDetails.setOnClickListener { onBackPressed() }
    }
}
