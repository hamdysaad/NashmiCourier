package com.mnasat.nashmi.courier.presentation.wallet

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
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.wallet.WalletVM
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentWalletBinding
import com.mnasat.nashmi.courier.domain.models.responses.ClaimResponse
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.dialog.AvailableServicesDialog
import com.mnasat.nashmi.courier.presentation.wallettransactions.TransactionDetailsActivity
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.wallet.chargewallet.CourierChargeWalletActivity
import com.mnasat.nashmi.courier.presentation.wallettransactions.adapters.WalletTransactionAdapter
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.wallettransactions.adapters.RecentWalletTransactionAdapter
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.presentation.wallettransactions.listeners.WalletTransactionsListeners
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.ItemTransactionHistory
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.WalletTransactionsUiStateItem
import com.sothree.slidinguppanel.SlidingUpPanelLayout
import kotlinx.android.synthetic.main.fragment_wallet.*
import kotlinx.android.synthetic.main.layout_wallet_main_content.*
import kotlinx.android.synthetic.main.layout_wallet_transaction_history.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.net.UnknownHostException


class WalletFragment : CourierBaseBackFragment<FragmentWalletBinding>(),
    WalletTransactionsListeners {


    private var availableServicesDialog: AvailableServicesDialog? = null
    private lateinit var rvHistory: RecyclerView
    private val allTransactionAdapter = WalletTransactionAdapter(this)
    private val recentTransactionAdapter = RecentWalletTransactionAdapter(this)

    private var transactions: MutableList<Any> = mutableListOf()
    private var isExpanded: Boolean = false
    private var walletValue: Double = 0.0
    private val model by viewModel<WalletViewModel>()
    private var emptyView: View? = null
    private val TAG = WalletFragment::class.java.simpleName
    private val mainActivityViewModel by viewModel<MainActivityViewModel>()
    private val runningOrderViewModel: RunningOrderViewModel by viewModel()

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
                model.getRecentTransactionHistory()
            } catch (e: UnknownHostException) {

            }

        }

        model.errorMessage.observe(viewLifecycleOwner, Observer { errorMessage ->
            context?.let { doToast(it, errorMessage) }
        })
        observeWalletTransaction()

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
                        }
                        isExpanded = true
                    } catch (e: Exception) {
                    }
                }
            }

        })
    }

    private fun getRunningOrders() {
        showDialogLoading()
        runningOrderViewModel.getRunningOrders()
    }

    private fun observeRunningOrders() {
        runningOrderViewModel.runningOrdersLiveData.observe(
            viewLifecycleOwner
        ) {
            hideDialogLoading()
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    numberOfOrders = it?.data?.size ?: 0
                    binding.walletFragment = this@WalletFragment

                }
                else -> ToastUtils.showErrorToast(
                    requireActivity(),
                    it.message ?: getString(R.string.anErrorOccured)
                )
            }

        }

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

    private fun observeWalletTransaction() {
        allTransactionAdapter.addLoadStateListener { loadState ->

            if (loadState.refresh is LoadState.Loading && !isDetached) {
                binding.layoutWalletTransaction.allTransactionProgress.visibility =
                    View.VISIBLE
            } else {
                binding.layoutWalletTransaction.allTransactionProgress.visibility = View.GONE
            }

            if (loadState.source.refresh is LoadState.NotLoading &&
                loadState.append.endOfPaginationReached && (allTransactionAdapter.itemCount
                    ?: 0) < 1
            ) {
                // getting the error
                val error = when {
                    loadState.prepend is LoadState.Error -> loadState.prepend as LoadState.Error
                    loadState.append is LoadState.Error -> loadState.append as LoadState.Error
                    loadState.refresh is LoadState.Error -> loadState.refresh as LoadState.Error
                    else -> null
                }

                error?.let {
                    if (it.error.message != null)
                        if (it.error.message?.isNotEmpty() == true)
                            Toast.makeText(requireContext(), it.error.message, Toast.LENGTH_LONG)
                                .show()
                }
            }
        }
        lifecycleScope.launchWhenResumed {
            model.transactionsFlowState.collect {
                // displayAllTransactionHistory
                binding.layoutWalletTransaction.rvTransactionHistory.layoutManager =
                    LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
                allTransactionAdapter.submitData(it)
                binding.layoutWalletTransaction.rvTransactionHistory.adapter = allTransactionAdapter
            }
        }

        lifecycleScope.launchWhenResumed {
            model.recentTransactionsFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        it.data?.let { it1 -> displayRecentTransactions(it1) }
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                    }
                    Status.LOADING -> showDialogLoading()
                }
            }
        }


    }

    private fun displayRecentTransactions(recentTransactions: MutableList<WalletTransactionsUiStateItem>) {
        binding.layoutWalletMain.rvRecentTransaction.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        recentTransactionAdapter.differ.submitList(recentTransactions)
        binding.layoutWalletMain.rvRecentTransaction.adapter = recentTransactionAdapter

    }

    override fun onResume() {
        super.onResume()
        try {
            registerBroadcastUpdateWallet()
            showDialogLoading()
            updateWallet()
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

//    @SuppressLint("WrongConstant")
//    private fun displayAllTransactionHistory() {
//        rvHistory = binding.layoutWalletTransaction.rvTransactionHistory
//        rvHistory.setHasFixedSize(true)
//        rvHistory.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
//        adapterHistory = context?.let { TransactionHistoryAdapter(it, transactions, this) }
//        rvHistory.adapter = adapterHistory
//    }
//
//    @SuppressLint("WrongConstant")
//    private fun displayRecentTransactions() {
//        val recentTransactions: MutableList<Any> = mutableListOf()
//        loop@ for (i in 0 until transactions.size) {
//            if (transactions[i] is TransactionItem)
//                recentTransactions.add(transactions[i])
//            if (recentTransactions.size == 3) break@loop
//        }
//
//        val adapterRecent = context?.let { TransactionHistoryAdapter(it, recentTransactions, this) }
//        val rvRecent = binding.layoutWalletMain.rvRecentTransaction
//        rvRecent.adapter = adapterRecent
//        adapterRecent?.notifyDataSetChanged()
//        rvRecent.scheduleLayoutAnimation()
//    }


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

    override val title: String?
        get() = context?.getString(R.string.wallet)

    override fun openTransactionDetails(itemTransactionHistory: ItemTransactionHistory) {
        val intent = Intent(context, TransactionDetailsActivity::class.java)
        intent.putExtra(ARG_TRANASCTION_DETAILS, itemTransactionHistory)
        startActivity(intent)
    }

}
