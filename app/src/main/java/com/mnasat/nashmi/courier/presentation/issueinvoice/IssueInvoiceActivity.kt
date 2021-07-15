package com.mnasat.nashmi.courier.presentation.issueinvoice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivituIssueInvoiceBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID

class IssueInvoiceActivity : CourierAppBaseActivity<ActivituIssueInvoiceBinding>() {

    override val layoutRes: Int
        get() = R.layout.activitu_issue_invoice

    override fun initUI(savedInstanceState: Bundle?) {

        instance = this@IssueInvoiceActivity
        val orderId = intent.getStringExtra(ORDER_ID)

        IssueInvoiceBottomSheetFragment.openIssueInvoiceBottomSheet(supportFragmentManager, orderId)

    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    companion object {

        var instance: IssueInvoiceActivity? = null

        fun navigateToPutPriceFragment(
            startForResult: ActivityResultLauncher<Intent>?,
            context: Context?,
            orderId: String?
        ) {

            startForResult?.launch(Intent(context, IssueInvoiceActivity::class.java).apply {

                putExtra(ORDER_ID, orderId)
            })

        }
    }
}