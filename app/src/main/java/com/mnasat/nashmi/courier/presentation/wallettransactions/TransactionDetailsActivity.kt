package com.mnasat.nashmi.courier.presentation.wallettransactions

import android.os.Bundle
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
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_transaction_details)
//
//
////
////        iv_transaction_type_transaction_details.text = transaction.transactionType
////        tv_transaction_desc_transaction_details.text = transaction.description
////
////        iv_time_transaction_details.text = transaction.createdAt.formattingDateAndTime()
//////        Log.e("createdAt", "onCreate: " + transaction.createdAt)
////
////
////        tv_wallet_label_transaction_details.text = transaction.transactionType
////        tv_transaction_value_transaction_details.text = transaction.amount.toString()
////                .plus(" ").plus(getString(R.string.currency_unit))
////        tv_transaction_id_details_activity.text = tv_transaction_id_details_activity.text.toString()
////                .plus(transaction.transactionNumber)
////
////        when (transaction.transactionTypeId) {
////            TransactionType.CREATE_ACCOUNT ->
////                iv_icon_transaction_details.setImageResource(R.drawable.icon_ionic_wallet)
////            TransactionType.DEPOSIT ->
////                iv_icon_transaction_details.setImageResource(R.drawable.icon_awesome_sign_out_alt_1)
////            TransactionType.WITHDRAW ->
////                iv_icon_transaction_details.setImageResource(R.drawable.icon_awesome_sign_out_alt)
////        }
//
//        ib_back_header_transaction_details.setOnClickListener {
//            onBackPressed()
//        }
//
//
//
//    }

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
