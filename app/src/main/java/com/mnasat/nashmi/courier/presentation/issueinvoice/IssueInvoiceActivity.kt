//package com.mnasat.nashmi.courier.presentation.issueinvoice
//
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import androidx.activity.result.ActivityResultLauncher
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.databinding.ActivituIssueInvoiceBinding
//import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
//import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderProcessViewModel
//import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID
//import org.koin.androidx.viewmodel.ext.android.viewModel
//import timber.log.Timber
//
//class IssueInvoiceActivity : CourierAppBaseActivity<ActivituIssueInvoiceBinding>() {
//
//    val viewModel by viewModel<OrderProcessViewModel>()
//
//    override val layoutRes: Int
//        get() = R.layout.activitu_issue_invoice
//
//    override fun initUI(savedInstanceState: Bundle?) {
//
//        val orderId = intent.getStringExtra(ORDER_ID)
//
//        IssueInvoiceBottomSheetFragment.openIssueInvoiceBottomSheet(supportFragmentManager, orderId)
//
//        viewModel.isOrderCanceled.observe(this@IssueInvoiceActivity) {
//            Timber.e("isOrderCanceled fired in issueInvoiceActivity")
//            if (it == orderId)
//                finish()
//        }
//
//
//        viewModel.isDriverChanged.observe(this@IssueInvoiceActivity) {
//            if (it == orderId)
//                finish()
//        }
//        viewModel.closeOrderBySystem.observe(this@IssueInvoiceActivity) {
//
//            if (it == orderId)
//                finish()
//
//        }
//        viewModel.userOrderPaidConfirmation.observe(this@IssueInvoiceActivity) {
//            if (it?.orderModel?.id == orderId)
//                finish()
//        }
//
//    }
//
//
//    companion object {
//
//
//        fun navigateToPutPriceFragment(
//            startForResult: ActivityResultLauncher<Intent>?,
//            context: Context?,
//            orderId: String?
//        ) {
//
//            startForResult?.launch(Intent(context, IssueInvoiceActivity::class.java).apply {
//
//                putExtra(ORDER_ID, orderId)
//            })
//
//        }
//    }
//}