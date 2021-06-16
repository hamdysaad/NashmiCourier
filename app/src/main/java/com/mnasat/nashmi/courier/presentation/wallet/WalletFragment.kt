package com.mnasat.nashmi.courier.presentation.wallet

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import androidx.activity.addCallback
import androidx.lifecycle.Observer
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.wallet.WalletVM
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentWalletBinding
import com.mnasat.nashmi.courier.domain.models.responses.ClaimResponse
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.dialog.AvailableServicesDialog
import com.mnasat.nashmi.courier.presentation.wallettransactions.TransactionDetailsActivity
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.wallet.chargewallet.CourierChargeWalletActivity
import com.mnasat.nashmi.courier.presentation.wallettransactions.TransactionHistoryAdapter
import com.mnasat.nashmi.courier.presentation.models.TransactionItem
import com.mnasat.nashmi.courier.presentation.models.TransactionMonthItem
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.getMonthName
import com.sothree.slidinguppanel.SlidingUpPanelLayout
import kotlinx.android.synthetic.main.fragment_wallet.*
import kotlinx.android.synthetic.main.layout_wallet_main_content.*
import kotlinx.android.synthetic.main.layout_wallet_transaction_history.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.net.UnknownHostException


class WalletFragment : CourierAppBaseAFragment<FragmentWalletBinding>(),
    TransactionHistoryAdapter.OnItemClickListener {


    private var availableServicesDialog: AvailableServicesDialog? = null
    private lateinit var rvHistory: RecyclerView
    private var adapterHistory: TransactionHistoryAdapter? = null
    var transactions: MutableList<Any> = mutableListOf()
    private var isExpanded: Boolean = false
    private var walletValue: Double = 0.0
    val model by viewModel<WalletViewModel>()
    var emptyView: View? = null
    val TAG = WalletFragment::class.java.simpleName
    lateinit var withdrawOptionsDialog: BottomSheetDialog
    private lateinit var accountsView: View

    val mainActivityViewModel by viewModel<MainActivityViewModel>()
    val runningOrderViewModel: RunningOrderViewModel by viewModel()

    val walletVM by sharedViewModel<WalletVM>()

    var ncb: ClaimResponse? = null
    var stc: ClaimResponse? = null

    var numberOfOrders = 0


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        initBottomDialogWithdraw()

        observeWalletValueUpdate()

        observeBanksResponse()

        observeRunningOrders()

        getRunningOrders()

        btnWithdraw.setOnClickListener {
            if (enableWithdraw())
                showBottomDialogWithdraw()
            else
                doToast(requireContext(), getString(R.string.finish_orders_then_withdraw))
        }

        btnTopupWallet?.setOnClickListener {
            startActivity(Intent(context, CourierChargeWalletActivity::class.java))
        }


        if (NetworkingUtils.isNetworkConnected) {
            try {
                model.getTransactionHistory()
            } catch (e: UnknownHostException) {

            }

        }

        model.errorMessage.observe(viewLifecycleOwner, Observer { errorMessage ->
            context?.let { doToast(it, errorMessage) }
        })

        model.transactionHistoryResponse.observe(viewLifecycleOwner, Observer { response ->
            transactions.clear()
            transactions = parseTransactionHistoryResponse(response)
            displayRecentTransactions()
            displayAllTransactionHistory()
        })

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            if (sliding_layout.panelState == SlidingUpPanelLayout.PanelState.EXPANDED) {
                sliding_layout.panelState = SlidingUpPanelLayout.PanelState.COLLAPSED
                return@addCallback
            }
            (activity as MainActivity).navController.popBackStack()
            (activity as MainActivity).navController.navigate(R.id.mainFragment)
        })


        sliding_layout.addPanelSlideListener(object : SlidingUpPanelLayout.PanelSlideListener {
            override fun onPanelSlide(panel: View?, slideOffset: Float) {}

            override fun onPanelStateChanged(
                panel: View?,
                previousState: SlidingUpPanelLayout.PanelState?,
                newState: SlidingUpPanelLayout.PanelState?
            ) {
                if (newState == SlidingUpPanelLayout.PanelState.COLLAPSED) {
                    try {
                        cl_wallet_panel.setBackgroundResource(R.drawable.top_cornered_yellow)
                        if (isExpanded) {
                            AnimationsUtils.rotateUp(ic_ic_slide_up_wallet_panel)
                        }
                        isExpanded = false
                    } catch (e: Exception) {

                    }
                }

                if (newState == SlidingUpPanelLayout.PanelState.EXPANDED) {
                    try {
                        cl_wallet_panel.setBackgroundResource(R.color.yellow_orange)
                        if (!isExpanded) {
                            AnimationsUtils.rotateDown(ic_ic_slide_up_wallet_panel)
                            sliding_layout.setScrollableView(rvHistory)
                        }
                        isExpanded = true
                    } catch (e: Exception) {
                    }
                }
            }

        })
    }

    private fun getRunningOrders() {
        checkInternetConnection {
            showDialogLoading()
            runningOrderViewModel.getNewRunningOrders()
        }
    }

    private fun observeRunningOrders() {
        runningOrderViewModel.newRunningOrdersLiveData.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer {

                hideDialogLoading()


                when (it.status) {

                    Status.LOADING -> showDialogLoading()

                    Status.SUCCESS -> {
                        numberOfOrders = it?.data?.newRunningOrdersResponse?.size ?: 0
                        binding.walletFragment = this@WalletFragment

                    }

                    else -> ToastUtils.showErrorToast(
                        requireActivity(),
                        it.message ?: getString(R.string.anErrorOccured)
                    )
                }

            })

        runningOrderViewModel.errorMessage.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            doToast(requireContext(), it)
        })
    }

    private fun initBottomDialogWithdraw() {
        availableServicesDialog = AvailableServicesDialog(requireActivity())
    }

    private fun showBottomDialogWithdraw() {
        if (availableServicesDialog?.dialog?.isShowing == true) return


        doRequest()
    }

    private fun doRequest() {
        Timber.e("doRequest: step1")
        showDialogLoading()
        model.getAvailableClaims().observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            Timber.e("observeBanksResponse: ")

            if (walletValue <= 0.0) {
                doToast(requireContext(), requireContext().getString(R.string.not_enough_balance))
                return@Observer
            }
            if (it?.response == null) {
                showNotAvailableDialog()
                return@Observer
            }

            ncb = it.response.firstOrNull { it.name == getString(R.string.NCB) }
            stc = it.response.firstOrNull { it.name == getString(R.string.STC) }
            if (stc?.isAvailable == false && ncb?.isAvailable == false) {
                showNotAvailableDialog()
                return@Observer
            }
            availableServicesDialog?.showDialog(ncb, stc)
        })
    }

    private fun observeBanksResponse() {
        model.banksResponseError.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            context?.let { it1 -> doToast(it1, getString(it)) }
        })
    }

    private fun showNotAvailableDialog() {
        ServiceNotAvailableDialog().showDialog()
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (activity != null) {
            try {
                observeWalletValueUpdate()
            } catch (e: KotlinNullPointerException) {

            }
        }
    }

    private fun observeWalletValueUpdate() {

        walletVM.onWalletValueRes.observe(requireActivity(), Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    walletValue = it.data?.response?.balance?.toDouble() ?: 0.0
                    binding.balanceValue = walletValue
                }

                else -> showErrorMsgDialog(
                    it.message
                        ?: context?.getString(R.string.anErrorOccured)
                )

            }

        })
    }


    private fun parseTransactionHistoryResponse(response: TransactionHistoryResponse): MutableList<Any> {
        response.transactionsList?.forEach { yearResponse ->
            yearResponse.monthData?.forEach { monthResponse ->
                val monthItem = TransactionMonthItem()
                monthItem.yearName = yearResponse.year.toString()
                monthItem.monthName = monthResponse.month?.getMonthName().toString()
                transactions.add(monthItem)
                monthResponse.dayData?.forEach {
                    val transactionItem = TransactionItem()
                    if (it.amount != null)
                        transactionItem.amount = it.amount!!

                    if (it.createdAt != null)
                        transactionItem.createdAt = it.createdAt!!

                    if (it.description != null)
                        transactionItem.description = it.description!!

                    if (it.transactionNumber != null)
                        transactionItem.transactionNumber = it.transactionNumber as String

                    if (it.transactionType != null)
                        transactionItem.transactionType = it.transactionType!!

                    if (it.transactionTypeId != null)
                        transactionItem.transactionTypeId = it.transactionTypeId!!

                    if (it.paymentId != null)
                        transactionItem.paymentId = it.paymentId as String

                    if (it.orderId != null)
                        transactionItem.orderId = it.orderId as String

                    transactions.add(transactionItem)
                }
            }
        }
        return transactions
    }

    override fun onResume() {
        super.onResume()

        try {
            registerBroadcastUpdateWallet()

            showDialogLoading()
            updateWallet()
            (activity as MainActivity).setToolbarTitle(getString(R.string.wallet))
//            (activity as MainActivity).setMarginBetweenToolbarAndFrag()
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }

    }

    override fun onPause() {
        super.onPause()

        registerBroadcastUpdateWallet(true)
    }

    override fun onStop() {
        super.onStop()
//        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
    }

    @SuppressLint("WrongConstant")
    private fun displayAllTransactionHistory() {
        rvHistory = binding.layoutWalletTransaction.rvTransactionHistory
        rvHistory.setHasFixedSize(true)
        rvHistory.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        adapterHistory = context?.let { TransactionHistoryAdapter(it, transactions, this) }
        rvHistory.adapter = adapterHistory
    }

    @SuppressLint("WrongConstant")
    private fun displayRecentTransactions() {
        val recentTransactions: MutableList<Any> = mutableListOf()
        loop@ for (i in 0 until transactions.size) {
            if (transactions[i] is TransactionItem)
                recentTransactions.add(transactions[i])
            if (recentTransactions.size == 3) break@loop
        }

        val adapterRecent = context?.let { TransactionHistoryAdapter(it, recentTransactions, this) }
        val rvRecent = binding.layoutWalletMain.rvRecentTransaction
        rvRecent.adapter = adapterRecent
        adapterRecent?.notifyDataSetChanged()
        rvRecent.scheduleLayoutAnimation()
    }

    override fun onTransactionItemClick(transaction: Any) {
        if (transaction !is TransactionItem)
            return


        val intent = Intent(context, TransactionDetailsActivity::class.java)
        intent.putExtra(ARG_TRANASCTION_DETAILS, transaction)
        startActivity(intent)
    }

    inner class ServiceNotAvailableDialog {
        var dialog: Dialog? = null
        lateinit var btnConfirmDialog: Button


        fun showDialog() {
            dialog = Dialog(activity!!)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.layout_service_not_available_dialog)
            dialog?.setCancelable(true)

            btnConfirmDialog = dialog?.findViewById(R.id.btnConfirmDialog)!!


            btnConfirmDialog.setOnClickListener {
                dialog?.dismiss()
            }


            dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog!!.window!!.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            if (!dialog!!.isShowing)
                dialog?.show()
        }


    }

    override val layoutRes: Int
        get() = R.layout.fragment_wallet

    override fun initUI(savedInstanceState: Bundle?) {}

    private fun registerBroadcastUpdateWallet(b: Boolean = true) {

        if (!b) {
            context?.let {
                LocalBroadcastManager.getInstance(it).unregisterReceiver(mFCMWalletUpdated)
            }
            return
        }

        context?.let {
            LocalBroadcastManager.getInstance(it)
                .registerReceiver(
                    mFCMWalletUpdated, IntentFilter(NotificationType.PAYMENT)
                )
        }

    }

    private val mFCMWalletUpdated = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateWallet()
        }
    }

    private fun updateWallet() {
        walletVM.updateWalletValue()
    }

    fun enableWithdraw(): Boolean {
        return walletValue > 0 && numberOfOrders == 0
    }

}
