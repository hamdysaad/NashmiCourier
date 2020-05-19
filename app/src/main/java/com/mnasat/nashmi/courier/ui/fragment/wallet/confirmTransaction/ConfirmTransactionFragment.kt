package com.mnasat.nashmi.courier.ui.fragment.wallet.confirmTransaction

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.Item
import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.dialogs.rate.CLAIM_FAILED
import com.mnasat.nashmi.courier.ui.dialogs.rate.CLAIM_SUCCESS
import com.mnasat.nashmi.courier.ui.dialogs.rate.ClaimResponseDialog
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory.WalletViewModel
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.fragment_confirm_transaction.view.*
import kotlinx.android.synthetic.main.fragment_help.*
import kotlinx.android.synthetic.main.item_bank_accounts.view.tvAccountNumber
import kotlinx.android.synthetic.main.item_bank_accounts.view.tvBankName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch


class ConfirmTransactionFragment : BaseFragment() {

    lateinit var request: UserClaimRequest
    var walletValue: Double = 0.0
    var amount = ""
    var chosenBank: Item? = null
    private val mainActivityViewModel by viewModels<MainActivityViewModel>()
    private val walletViewModel by viewModels<WalletViewModel>()
    var showDialog = false
    lateinit var rootview: View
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
            showDialog = true
            getDriverBalance()
        })
        walletViewModel.claimError.observe(viewLifecycleOwner, Observer {
            ClaimResponseDialog().showDialog(activity = activity!!, amount = null, remaining = null, type = CLAIM_FAILED)

        })
    }

    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (chosenBank != null) {
            rootview.tvBankName.text = chosenBank?.bankName.toString()
            rootview.tvAccountNumber.text = chosenBank?.iban.toString()
        }
        rootview.btnTransfer.setOnClickListener {
            if (validate()) {
                GlobalScope.launch(Dispatchers.Main) {
                    walletViewModel.claimMoney(request)
                }
            }
        }
    }

    private fun validate(): Boolean {
        if (walletValue == 0.0) {
            doToast(context!!, "Your balance is 0.0")
            return false
        }
        if (rootview.etAmount.text.isEmpty()) {
            rootview.etAmount.error = context!!.getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }
        if (Integer.parseInt(rootview.etAmount.text.toString()).equals(0)) {
            rootview.etAmount.error = context!!.getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }
        if (chosenBank == null) {
            doToast(context!!, "Error choosing bank, please try again!")
            return false
        }
        amount = rootview.etAmount.text.toString()
        request = UserClaimRequest(amount = Integer.parseInt(amount), bankAccountId = chosenBank!!.bankId!!, claimType = ClaimType.NCBBank.value)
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
            mainActivityViewModel.balanceResponseLiveData.observe(this, Observer {
                if (it.response != null) {
                    rootview.tv_wallet_value_wallet_main.text = it.response.balance.toString()
                    walletValue = it.response.balance
                }

                if (showDialog) {
                    ClaimResponseDialog().showDialog(activity = activity!!, amount = amount, remaining = walletValue.toString(), type = CLAIM_SUCCESS)
                    showDialog = false
                }

            })
        }
    }
}
