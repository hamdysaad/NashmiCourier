package com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mlsdev.animatedrv.AnimatedRecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.availableClaimResponse.ClaimResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction.TransactionHistoryResponse
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.fragment.wallet.transaction.TransactionDetailsActivity
import com.mnasat.nashmi.courier.utilis.ARG_TRANASCTION_DETAILS
import com.mnasat.nashmi.courier.utilis.AnimationsUtils
import com.mnasat.nashmi.courier.utilis.DateUtils.getMonthName
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.doToast
import com.sothree.slidinguppanel.SlidingUpPanelLayout
import kotlinx.android.synthetic.main.fragment_wallet.*
import kotlinx.android.synthetic.main.layout_accounts.view.*
import kotlinx.android.synthetic.main.layout_accounts2.view.*
import kotlinx.android.synthetic.main.layout_wallet_main_content.*
import kotlinx.android.synthetic.main.layout_wallet_transaction_history.*
import java.net.UnknownHostException


class WalletFragment : Fragment(), TransactionHistoryAdapter.OnItemClickListener {

    private lateinit var rvHistory: RecyclerView
    private lateinit var adapterHistory: TransactionHistoryAdapter
    var transactions: MutableList<Any> = mutableListOf()
    private lateinit var rootView: View
    private var isExpanded: Boolean = false
    private var walletValue: Double = 0.0
    val model by viewModels<WalletViewModel>()
    var emptyView: View? = null
    val TAG = WalletFragment::class.java.simpleName
    private lateinit var sharedViewModel: SharedViewModel
    lateinit var withdrawOptionsDialog: BottomSheetDialog
    private lateinit var accountsView: View

    val mainActivityViewModel by viewModels<MainActivityViewModel>()
    var ncb: ClaimResponse? = null
    var stc: ClaimResponse? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (activity is MainActivity)
            sharedViewModel = ViewModelProviders.of(requireActivity()).get(SharedViewModel::class.java)

    }

    @SuppressLint("WrongConstant")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_wallet, container, false)
        emptyView = rootView.findViewById(R.id.transactionHistoryEmptyView)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainActivityViewModel.getBalance()
        mainActivityViewModel.balanceResponseLiveData.observe(viewLifecycleOwner, Observer {
            walletValue = it.response.balance
            tv_wallet_value_wallet_main.text = walletValue.toString()

        })
        observeBanksResponse()

        btnWithdraw.setOnClickListener {
            doRequest()
            btnWithdraw.isEnabled = false
        }



        if (NetworkingUtils.isNetworkConnected) {
            try {
                model.getTransactionHistory()
            } catch (e: UnknownHostException) {

            }

        }

        model.errorMessage.observe(viewLifecycleOwner, Observer { errorMessage ->
            doToast(requireContext(), errorMessage)
        })

        model.transactionHistoryResponse.observe(viewLifecycleOwner, Observer { response ->
            transactions.clear()
            transactions = parseTransactionHistoryResponse(response)
            displayRecentTransactions()
            displayAllTransactionHistory()
        })

        ib_back_header_wallet_main.setOnClickListener {
            requireActivity().onBackPressed()
        }


        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            if (sliding_layout.panelState == SlidingUpPanelLayout.PanelState.EXPANDED) {
                sliding_layout.panelState = SlidingUpPanelLayout.PanelState.COLLAPSED
                return@addCallback
            }
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
        })


        sliding_layout.addPanelSlideListener(object : SlidingUpPanelLayout.PanelSlideListener {
            override fun onPanelSlide(panel: View?, slideOffset: Float) {}

            override fun onPanelStateChanged(panel: View?, previousState: SlidingUpPanelLayout.PanelState?, newState: SlidingUpPanelLayout.PanelState?) {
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

    private fun doRequest() {
        Log.e(TAG, "doRequest: step1")
        model.getAvailableClaims()
    }

    private fun observeBanksResponse() {
        model.banksResponse.observe(viewLifecycleOwner, Observer {
            btnWithdraw.isEnabled = true

            Log.e(TAG, "observeBanksResponse: ")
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
            initWithdrawOptionsDialog()

            if (!withdrawOptionsDialog.isShowing)
                withdrawOptionsDialog.show()


        })
        model.banksResponseError.observe(viewLifecycleOwner, Observer {
            btnWithdraw.isEnabled = true
            doToast(requireContext(), getString(it))
        })
    }

    private fun showNotAvailableDialog() {
        ServiceNotAvailableDialog().showDialog()
    }

    private fun initWithdrawOptionsDialog() {
        withdrawOptionsDialog = BottomSheetDialog(requireActivity())
        accountsView = LayoutInflater.from(context)
                .inflate(R.layout.layout_accounts2, null)
        withdrawOptionsDialog.setContentView(accountsView)

        if (ncb?.isAvailable == false)
            accountsView.cl_ncb.visibility = View.GONE
        if (stc?.isAvailable == false)
            accountsView.cl_stc.visibility = View.GONE

        accountsView.cl_ncb.setOnClickListener {
            withdrawOptionsDialog.dismiss()
            (activity as MainActivity).navController!!.navigate(R.id.accountDetailsFragment)

        }

        accountsView.cl_stc.setOnClickListener {
            withdrawOptionsDialog.dismiss()
           // todo add new

        }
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
        sharedViewModel.walletValueLiveData.observe(requireActivity(), Observer {
            if (isAdded && it != null) {
                tv_wallet_value_wallet_main.text = it.toString()
                //if (NetworkingUtils.isNetworkConnected)
                //model.getTransactionHistory()
            }
        })
    }


    private fun parseTransactionHistoryResponse(response: TransactionHistoryResponse): MutableList<Any> {
        response.response.forEach { yearResponse ->
            yearResponse.monthData.forEach { monthResponse ->
                val monthItem = TransactionMonthItem()
                monthItem.yearName = yearResponse.year.toString()
                monthItem.monthName = monthResponse.month.getMonthName()
                transactions.add(monthItem)
                monthResponse.dayData.forEach {
                    val transactionItem = TransactionItem()
                    if (it.amount != null)
                        transactionItem.amount = it.amount

                    if (it.createdAt != null)
                        transactionItem.createdAt = it.createdAt

                    if (it.description != null)
                        transactionItem.description = it.description

                    if (it.transactionNumber != null)
                        transactionItem.transactionNumber = it!!.transactionNumber as String

                    if (it.transactionType != null)
                        transactionItem.transactionType = it.transactionType

                    if (it.transactionTypeId != null)
                        transactionItem.transactionTypeId = it.transactionTypeId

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
        (activity as MainActivity).setToolbarTitle(getString(R.string.wallet))
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
    }

    @SuppressLint("WrongConstant")
    private fun displayAllTransactionHistory() {
        rvHistory = rootView.findViewById(R.id.rv_transaction_history) as RecyclerView
        rvHistory.setHasFixedSize(true)
        rvHistory.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        adapterHistory = TransactionHistoryAdapter(requireContext(), transactions, this)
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

        val adapterRecent = TransactionHistoryAdapter(requireContext(), recentTransactions, this)
        val rvRecent = rootView.findViewById(R.id.rv_recent_transaction) as AnimatedRecyclerView
        rvRecent.adapter = adapterRecent
        adapterRecent.notifyDataSetChanged()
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
            dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            if (!dialog!!.isShowing)
                dialog?.show()
        }


    }

}
