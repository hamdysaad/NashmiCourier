package com.mnasat.nashmi.courier.ui.fragment.wallet.confirmTransaction

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.Item
import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.ui.activity.PersistantViewModel
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.dialogs.CLAIM_FAILED
import com.mnasat.nashmi.courier.ui.dialogs.CLAIM_SUCCESS
import com.mnasat.nashmi.courier.ui.dialogs.ClaimResponseDialog
import com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory.WalletViewModel
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.doToast
import com.mnasat.nashmi.courier.utilis.hideBankAccountNumber
import kotlinx.android.synthetic.main.fragment_confirm_transaction.*
import kotlinx.android.synthetic.main.fragment_confirm_transaction.view.*
import kotlinx.android.synthetic.main.item_bank_accounts.view.tvAccountNumber
import kotlinx.android.synthetic.main.item_bank_accounts.view.tvBankName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel


class ConfirmTransactionFragment : BaseFragment() {
    private var isClicked = false

    lateinit var request: UserClaimRequest
    private var walletValue: Double = 0.0
    var amount = ""
    var chosenBank: Item? = null
    private val mainActivityViewModel: MainActivityViewModel by viewModel()
    private val walletViewModel by viewModel<WalletViewModel>()
    var showDialog = false
    lateinit var rootview: View

    val sharedViewModel by viewModel<SharedViewModel>()
    val persistantViewModel by activityViewModels<PersistantViewModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        getPassedArgs()
        getDriverBalance()
        observeClaimResponse()
        rootview = inflater.inflate(R.layout.fragment_confirm_transaction, container, false)
        return rootview
    }

    @SuppressLint("NewApi")
    private fun observeClaimResponse() {
        walletViewModel.claimResponse.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            btnTransfer.isEnabled = true

            showDialog = true
            getDriverBalance()
            navigateToWallet()
        })
        walletViewModel.claimError.observe(viewLifecycleOwner, Observer {
            btnTransfer.isEnabled = true
            activity?.let { it1 -> ClaimResponseDialog().showDialog(activity = it1, amount = null, remaining = null, type = CLAIM_FAILED, errorString = it) }

        })
    }

    private fun navigateToWallet() {
        (activity as MainActivity).navController?.popBackStack()
        (activity as MainActivity).navController?.navigate(R.id.walletFragment)
    }

    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (chosenBank != null) {
            rootview.tvBankName.text = chosenBank?.bankName.toString()
            rootview.tvAccountNumber.text = hideBankAccountNumber(chosenBank?.number.toString())
        }
        rootview.btnTransfer.setOnClickListener {
            if (validate()) {
                btnTransfer.isEnabled = false
                GlobalScope.launch(Dispatchers.Main) {
                    walletViewModel.claimMoney(request)
                }
            }
        }

        ivShowBank.setOnClickListener {
            if (isClicked) {
                isClicked = false
                ivShowBank.setImageResource(R.drawable.ic_password_visible)
                tvAccountNumber.text = hideBankAccountNumber(chosenBank?.number.toString())
            } else {
                isClicked = true
                ivShowBank.setImageResource(R.drawable.ic_password_invisible)
                tvAccountNumber.text = chosenBank?.number.toString()
            }
        }
    }

    private fun validate(): Boolean {
        if (walletValue <= 0.0) {
            doToast(requireContext(), getString(R.string.not_enough_balance))
            return false
        }
        if (rootview.etAmount.text.isEmpty()) {
            rootview.etAmount.error = context?.getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }
        if (Integer.parseInt(rootview.etAmount.text.toString()) == 0) {
            rootview.etAmount.error = context?.getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }
        if (Integer.parseInt(etAmount.text.toString()) > 2000) {
            context?.let { doToast(it, getString(R.string.max_value_for_transaction)) }
            return false
        }
        if (Integer.parseInt(etAmount.text.toString()) > walletValue) {
            context?.let { doToast(it, getString(R.string.not_enough_balance)) }
            rootview.etAmount.error = context?.getString(R.string.amount_cannot_be_greater_than) + " " + walletValue
            return false
        }


        if (chosenBank == null) {
            context?.let { doToast(it, "Error choosing bank, please try again!") }
            return false
        }
        amount = rootview.etAmount.text.toString()
        request = UserClaimRequest(amount = Integer.parseInt(amount), bankAccountId = chosenBank!!.id!!, claimType = ClaimType.NCBBank.value)
        return true


    }

    private fun getPassedArgs() {
        chosenBank = try {
            arguments?.getParcelable<Item>("chosenBank")
        } catch (e: Exception) {
            Item()
        }
    }

    @SuppressLint("NewApi")
    fun getDriverBalance() {
        if (NetworkingUtils.isNetworkConnected) {
            mainActivityViewModel.getBalance()
            mainActivityViewModel.balanceResponseLiveData.observe(viewLifecycleOwner, Observer {
                if (it.response != null) {
                    persistantViewModel.updateWalletValue(it.response.balance)

                    rootview.tv_wallet_value_wallet_main.text = it.response.balance.toString()
                    walletValue = it.response.balance
                }

                try {
                    if (showDialog) {
                        activity?.let { it1 -> ClaimResponseDialog().showDialog(activity = it1, amount = amount, remaining = walletValue.toString(), type = CLAIM_SUCCESS, errorString = null) }
                        showDialog = false
                    }
                } catch (e: Exception) {

                }

            })
        }
    }
}
