package com.mnasat.nashmi.courier.presentation.wallettransactions

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.wallet.WalletVM
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.BankItem
import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.dialog.CLAIM_FAILED
import com.mnasat.nashmi.courier.presentation.dialog.CLAIM_SUCCESS
import com.mnasat.nashmi.courier.presentation.dialog.ClaimResponseDialog
import com.mnasat.nashmi.courier.presentation.wallet.CourierWalletViewModel
import com.mnasat.nashmi.courier.presentation.models.ClaimType
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.hideBankAccountNumber
import kotlinx.android.synthetic.main.fragment_confirm_transaction.*
import kotlinx.android.synthetic.main.fragment_confirm_transaction.view.*
import kotlinx.android.synthetic.main.item_bank_accounts.view.tvAccountNumber
import kotlinx.android.synthetic.main.item_bank_accounts.view.tvBankName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class ConfirmTransactionFragment : BaseFragment() {
    private var isClicked = false

    lateinit var request: UserClaimRequest
    private var walletValue: Double = 0.0
    var amount = ""
    var chosenBank: BankItem? = null
    private val walletViewModel by viewModel<CourierWalletViewModel>()
    var showDialog = false
    lateinit var rootview: View

    val walletVM by sharedViewModel<WalletVM>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        getPassedArgs()
        observeClaimResponse()
        rootview = inflater.inflate(R.layout.fragment_confirm_transaction, container, false)
        return rootview
    }

    @SuppressLint("NewApi")
    private fun observeClaimResponse() {
        walletViewModel.claimResponse.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            if (it == null) return@Observer
            btnTransfer.isEnabled = true

            showDialog = true

            observeWalletValueUpdate()

            try {
                if (showDialog) {
                    activity?.let { it1 -> ClaimResponseDialog().showDialog(activity = it1, amount = amount, remaining = walletValue.toString(), type = CLAIM_SUCCESS, errorString = null) }
                    showDialog = false
                }
            } catch (e: Exception) {

            }

            navigateToWallet()
        })
        walletViewModel.claimError.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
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
          ClickUtills.canClick {
              if (validate()) {
                  btnTransfer.isEnabled = false
                  GlobalScope.launch(Dispatchers.Main) {
                      showDialogLoading()
                      walletViewModel.claimMoney(request)
                  }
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

        observeWalletValueUpdate()
    }

    private fun observeWalletValueUpdate() {

        walletVM.onWalletValueRes.observe(requireActivity(), Observer {

            hideDialogLoading()

            when(it.status ){

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    walletValue = it.data?.response?.balance?.toDouble() ?: 0.0

                    rootview.tv_wallet_value_wallet_main.text = walletValue.toString()
                }

                else -> showErrorMsgDialog(it.message ?: context?.getString(R.string.anErrorOccured))

            }

        })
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
        request = UserClaimRequest(amount = amount.toDoubleOrNull(), bankAccountId = chosenBank!!.id!!, claimType = ClaimType.NCBBank.value)
        return true


    }

    private fun getPassedArgs() {
        chosenBank = try {
            arguments?.getParcelable<BankItem>("chosenBank")
        } catch (e: Exception) {
            BankItem()
        }
    }

}
