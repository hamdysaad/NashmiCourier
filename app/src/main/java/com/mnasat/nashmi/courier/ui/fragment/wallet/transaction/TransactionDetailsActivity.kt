package com.mnasat.nashmi.courier.ui.fragment.wallet.transaction

import android.os.Bundle
import android.util.Log
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory.TransactionItem
import com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory.TransactionType
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.DateUtils.formattingDateAndTime
import kotlinx.android.synthetic.main.activity_transaction_details.*

class TransactionDetailsActivity : BaseActivity() {
    private lateinit var transaction: TransactionItem

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction_details)

        try {

            val transactionExtra = intent.getSerializableExtra(ARG_TRANASCTION_DETAILS) as TransactionItem?

            if(transactionExtra == null){
                ToastUtils.showErrorToast(this , getString(R.string.anErrorOccured))
                onBackPressed()
                return
            }

            transaction =  transactionExtra


        } catch (e: Exception) {
            e.printStackTrace()
            ToastUtils.showErrorToast(this , getString(R.string.anErrorOccured))
            onBackPressed()
            return
        }


        iv_transaction_type_transaction_details.text = transaction.transactionType
        tv_transaction_desc_transaction_details.text = transaction.description

        iv_time_transaction_details.text = transaction.createdAt.formattingDateAndTime()
//        Log.e("createdAt", "onCreate: " + transaction.createdAt)


        tv_wallet_label_transaction_details.text = transaction.transactionType
        tv_transaction_value_transaction_details.text = transaction.amount.toString()
                .plus(" ").plus(getString(R.string.currency_unit))
        tv_transaction_id_details_activity.text = tv_transaction_id_details_activity.text.toString()
                .plus(transaction.transactionNumber)

        when (transaction.transactionTypeId) {
            TransactionType.CREATE_ACCOUNT ->
                iv_icon_transaction_details.setImageResource(R.drawable.icon_ionic_wallet)
            TransactionType.DEPOSIT ->
                iv_icon_transaction_details.setImageResource(R.drawable.icon_awesome_sign_out_alt_1)
            TransactionType.WITHDRAW ->
                iv_icon_transaction_details.setImageResource(R.drawable.icon_awesome_sign_out_alt)
        }

        ib_back_header_transaction_details.setOnClickListener {
            onBackPressed()
        }



    }
}
